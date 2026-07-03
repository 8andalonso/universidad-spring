package com.example.controllers;

import java.io.IOException;
import java.nio.file.Files;
import java.nio.file.Path;
import java.util.logging.Level;
import java.util.logging.Logger;

import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.validation.BindingResult;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.ModelAttribute;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.multipart.MultipartFile;

import com.example.entities.Profesor;
import com.example.services.FacultadService;
import com.example.services.ProfesorService;

import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;

/**
 * Controlador MVC para el CRUD de profesores.
 * Rutas: /profesores/listar, /alta, /persistir, /details/{id}, /update/{id}, /delete/{id}
 */
@Controller
@RequestMapping("/profesores")
@RequiredArgsConstructor
public class ProfesorController {

    private static final Logger LOG = Logger.getLogger(ProfesorController.class.getName());
    private static final Path CARPETA_IMAGENES = Path.of("src/main/resources/static/imagenes");

    private final ProfesorService profesorService;
    private final FacultadService facultadService;

    /** Listado (Read) */
    @GetMapping("/listar")
    public String listarProfesores(Model model) {
        model.addAttribute("profesores", profesorService.getAllProfesores());
        return "listadoProfesores";
    }

    /** Formulario de alta (Create) */
    @GetMapping("/alta")
    public String mostrarFormularioAlta(Model model, @ModelAttribute Profesor profesor) {
        model.addAttribute("facultades", facultadService.getAllFacultades());
        return "formAltaModifProfe";
    }

    /** Procesa tanto el alta como la modificacion */
    @PostMapping("/persistir")
    public String procesarFormulario(
            Model model,
            @Valid @ModelAttribute Profesor profesor,
            BindingResult result,
            @RequestParam(name = "file", required = false) MultipartFile file) {

        if (result.hasErrors()) {
            model.addAttribute("facultades", facultadService.getAllFacultades());
            return "formAltaModifProfe";
        }

        if (file != null && !file.isEmpty()) {
            guardarFoto(profesor, file);
        } else if (profesor.getId() != 0) {
            // Modificacion sin foto nueva: se conserva la que ya tenia
            Profesor existente = profesorService.getProfesorById(profesor.getId());
            profesor.setFoto(existente.getFoto());
        }

        LOG.info("Persistiendo profesor: " + profesor);
        profesorService.saveProfesor(profesor);

        return "redirect:/profesores/listar";
    }

    /** Detalles: nombre y apellidos, facultad y foto */
    @GetMapping("/details/{id}")
    public String mostrarDetalles(Model model, @PathVariable("id") int idProfesor) {
        model.addAttribute("profesor", profesorService.getProfesorById(idProfesor));
        return "detalleProfe";
    }

    /** Formulario de modificacion (Update) */
    @GetMapping("/update/{id}")
    public String mostrarFormularioModificacion(Model model, @PathVariable("id") int idProfesor) {
        model.addAttribute("profesor", profesorService.getProfesorById(idProfesor));
        model.addAttribute("facultades", facultadService.getAllFacultades());
        return "formAltaModifProfe";
    }

    /** Eliminacion (Delete): borra tambien la foto del disco si existe */
    @GetMapping("/delete/{id}")
    public String eliminarProfesor(@PathVariable("id") int idProfesor) {

        Profesor profesor = profesorService.getProfesorById(idProfesor);

        if (profesor.getFoto() != null) {
            try {
                Files.deleteIfExists(CARPETA_IMAGENES.resolve(profesor.getFoto()));
            } catch (IOException e) {
                LOG.log(Level.WARNING, "No se pudo borrar la foto del profesor " + idProfesor, e);
            }
        }

        profesorService.deleteProfesor(idProfesor);
        return "redirect:/profesores/listar";
    }

    /** Guarda la imagen recibida en static/imagenes y asigna el nombre al profesor */
    private void guardarFoto(Profesor profesor, MultipartFile file) {
        try {
            Path destino = CARPETA_IMAGENES.toAbsolutePath().resolve(file.getOriginalFilename());
            Files.write(destino, file.getBytes());
            profesor.setFoto(file.getOriginalFilename());
        } catch (IOException e) {
            LOG.log(Level.SEVERE, "Error guardando la foto del profesor", e);
        }
    }

}
