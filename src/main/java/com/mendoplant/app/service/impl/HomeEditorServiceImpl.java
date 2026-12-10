package com.mendoplant.app.service.impl;

import com.mendoplant.app.dto.CategoriaCarruselDTO;
import com.mendoplant.app.model.HomeCategoria;
import com.mendoplant.app.model.Plant;
import com.mendoplant.app.repository.HomeCategoriaRepository;
import com.mendoplant.app.repository.PlantRepository;
import com.mendoplant.app.service.HomeEditorService;
import com.mendoplant.app.service.SiteConfigService;
import com.mendoplant.app.util.TextoEncodingUtil;
import lombok.RequiredArgsConstructor;
import org.springframework.core.io.ResourceLoader;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.web.multipart.MultipartFile;

import java.io.IOException;
import java.nio.file.Files;
import java.nio.file.Path;
import java.nio.file.Paths;
import java.util.ArrayList;
import java.util.LinkedHashMap;
import java.util.LinkedHashSet;
import java.util.List;
import java.util.Map;
import java.util.Set;
import java.util.stream.Stream;

@Service
@RequiredArgsConstructor
public class HomeEditorServiceImpl implements HomeEditorService {

    private static final String RUTA_FONDOS = "images/backgrounds";
    private static final String URL_FONDO_POR_DEFECTO = "/images/backgrounds/background.jpg";
    private static final Set<String> EXTENSIONES = Set.of(".jpg", ".jpeg", ".png", ".gif", ".webp", ".svg", ".avif");

    private final SiteConfigService siteConfigService;
    private final HomeCategoriaRepository homeCategoriaRepository;
    private final PlantRepository plantRepository;
    private final ResourceLoader resourceLoader;

    @Override
    @Transactional(readOnly = true)
    public Map<String, String> textos() {
        Map<String, String> valores = new LinkedHashMap<>();
        for (String clave : CLAVES_TEXTO) {
            String valor = siteConfigService.obtener(clave, "");
            valores.put(clave, valor == null ? "" : valor);
        }
        return valores;
    }

    @Override
    @Transactional
    public void guardarTextos(Map<String, String> valores) {
        if (valores == null) {
            return;
        }
        for (Map.Entry<String, String> entrada : valores.entrySet()) {
            String valor = entrada.getValue();
            siteConfigService.guardar(entrada.getKey(), valor == null ? "" : valor.trim());
        }
    }

    @Override
    public String fondoActual() {
        String fondo = siteConfigService.obtener("HOME_BACKGROUND", URL_FONDO_POR_DEFECTO);
        return fondo == null || fondo.isBlank() ? URL_FONDO_POR_DEFECTO : fondo;
    }

    @Override
    public List<String> fondosDisponibles() {
        Set<String> urls = new LinkedHashSet<>();
        agregarFondosDe(directorioFuentes(), urls);
        Path compilado = directorioCompilado();
        if (compilado != null) {
            agregarFondosDe(compilado, urls);
        }
        urls.add(fondoActual());
        return new ArrayList<>(urls);
    }

    @Override
    @Transactional
    public String guardarFondo(MultipartFile archivo) {
        if (archivo == null || archivo.isEmpty()) {
            return fondoActual();
        }
        String tipo = archivo.getContentType();
        if (tipo == null || !tipo.startsWith("image/")) {
            throw new IllegalArgumentException("El archivo seleccionado no es una imagen.");
        }
        try {
            Path fuente = directorioFuentes();
            Files.createDirectories(fuente);
            String nombre = nombreLibre(fuente, nombreSeguro(archivo.getOriginalFilename(), tipo));
            byte[] bytes = archivo.getBytes();
            Files.write(fuente.resolve(nombre), bytes);
            Path compilado = directorioCompilado();
            if (compilado != null) {
                Files.createDirectories(compilado);
                Files.write(compilado.resolve(nombre), bytes);
            }
            String url = "/images/backgrounds/" + nombre;
            siteConfigService.guardar("HOME_BACKGROUND", url);
            return url;
        } catch (IOException e) {
            throw new IllegalStateException("No se pudo guardar la imagen de fondo.", e);
        }
    }

    @Override
    @Transactional(readOnly = true)
    public List<CategoriaCarruselDTO> categoriasCarrusel() {
        return homeCategoriaRepository.findAllByActivaTrueOrderByOrdenAsc().stream()
                .map(categoria -> CategoriaCarruselDTO.builder()
                        .id(categoria.getId())
                        .nombre(TextoEncodingUtil.normalizar(categoria.getNombre()))
                        .orden(categoria.getOrden())
                        .activa(categoria.isActiva())
                        .plantas(new ArrayList<>(categoria.getPlantas()))
                        .build())
                .toList();
    }

    @Override
    @Transactional
    public HomeCategoria guardarCategoria(Long id, String nombre, Integer orden, List<Long> plantaIds) {
        if (nombre == null || nombre.isBlank()) {
            throw new IllegalArgumentException("El nombre de la categoría es obligatorio.");
        }
        HomeCategoria categoria = id == null ? HomeCategoria.builder().build()
                : homeCategoriaRepository.findById(id).orElseGet(() -> HomeCategoria.builder().build());
        categoria.setNombre(TextoEncodingUtil.normalizar(nombre).trim());
        categoria.setOrden(orden == null ? 0 : orden);
        categoria.setActiva(true);

        Map<Long, Plant> disponibles = new LinkedHashMap<>();
        if (plantaIds != null && !plantaIds.isEmpty()) {
            Set<Long> ids = new LinkedHashSet<>(plantaIds);
            for (Plant planta : plantRepository.findAllById(ids)) {
                disponibles.put(planta.getId(), planta);
            }
        }
        List<Plant> plantas = new ArrayList<>();
        if (plantaIds != null) {
            for (Long plantaId : new LinkedHashSet<>(plantaIds)) {
                Plant planta = disponibles.get(plantaId);
                if (planta != null) {
                    plantas.add(planta);
                }
            }
        }
        categoria.setPlantas(plantas);
        return homeCategoriaRepository.save(categoria);
    }

    @Override
    @Transactional
    public void eliminarCategoria(Long id) {
        if (id != null) {
            homeCategoriaRepository.deleteById(id);
        }
    }

    private void agregarFondosDe(Path directorio, Set<String> urls) {
        if (directorio == null || !Files.isDirectory(directorio)) {
            return;
        }
        try (Stream<Path> stream = Files.list(directorio)) {
            stream.filter(Files::isRegularFile)
                    .map(p -> p.getFileName().toString())
                    .filter(this::esImagen)
                    .sorted(String.CASE_INSENSITIVE_ORDER)
                    .forEach(nombre -> urls.add("/images/backgrounds/" + nombre));
        } catch (IOException ignored) {
        }
    }

    private boolean esImagen(String nombre) {
        int punto = nombre.lastIndexOf('.');
        return punto > 0 && EXTENSIONES.contains(nombre.substring(punto).toLowerCase());
    }

    private String nombreLibre(Path directorio, String nombre) {
        if (!Files.exists(directorio.resolve(nombre))) {
            return nombre;
        }
        int punto = nombre.lastIndexOf('.');
        String base = punto > 0 ? nombre.substring(0, punto) : nombre;
        String extension = punto > 0 ? nombre.substring(punto) : "";
        int sufijo = 2;
        while (Files.exists(directorio.resolve(base + "-" + sufijo + extension))) {
            sufijo++;
        }
        return base + "-" + sufijo + extension;
    }

    private String nombreSeguro(String original, String tipo) {
        String nombre = original == null || original.isBlank() ? "background" : Paths.get(original).getFileName().toString();
        int punto = nombre.lastIndexOf('.');
        String base = punto > 0 ? nombre.substring(0, punto) : "background";
        String extension = punto > 0 ? nombre.substring(punto) : extensionPorTipo(tipo);
        base = base.replaceAll("[^a-zA-Z0-9._-]", "_");
        extension = extension.replaceAll("[^a-zA-Z0-9.]", "").toLowerCase();
        if (extension.isBlank()) {
            extension = extensionPorTipo(tipo);
        }
        return base + extension;
    }

    private String extensionPorTipo(String tipo) {
        if (tipo != null && tipo.contains("png")) return ".png";
        if (tipo != null && tipo.contains("webp")) return ".webp";
        if (tipo != null && tipo.contains("gif")) return ".gif";
        if (tipo != null && tipo.contains("svg")) return ".svg";
        return ".jpg";
    }

    private Path directorioFuentes() {
        Path fuente = Path.of(System.getProperty("user.dir"), "src", "main", "resources", "static", RUTA_FONDOS);
        if (Files.isDirectory(fuente)) {
            return fuente;
        }
        try {
            return resourceLoader.getResource("classpath:static/" + RUTA_FONDOS).getFile().toPath();
        } catch (IOException e) {
            return fuente;
        }
    }

    private Path directorioCompilado() {
        Path raiz = Path.of(System.getProperty("user.dir"), "target", "classes", "static");
        return Files.isDirectory(raiz) ? raiz.resolve(RUTA_FONDOS) : null;
    }
}
