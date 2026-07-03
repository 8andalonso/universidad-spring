package com.example;

import java.math.BigDecimal;
import java.time.LocalDate;
import java.util.Set;

import org.springframework.boot.CommandLineRunner;
import org.springframework.boot.SpringApplication;
import org.springframework.boot.autoconfigure.SpringBootApplication;

import com.example.entities.Correo;
import com.example.entities.Estudiante;
import com.example.entities.Facultad;
import com.example.entities.Profesor;
import com.example.entities.Telefono;
import com.example.models.Genero;
import com.example.services.EstudianteService;
import com.example.services.FacultadService;
import com.example.services.ProfesorService;

import lombok.RequiredArgsConstructor;

@SpringBootApplication
@RequiredArgsConstructor
public class UniversidadSpringApplication implements CommandLineRunner {

    private final EstudianteService estudianteService;
    private final ProfesorService profesorService;
    private final FacultadService facultadService;

    public static void main(String[] args) {
        SpringApplication.run(UniversidadSpringApplication.class, args);
    }

    @Override
    public void run(String... args) throws Exception {

        // ---------- Facultades ----------
        Facultad ingenieria = Facultad.builder().nombre("Ingeniería").build();
        Facultad medicina = Facultad.builder().nombre("Medicina").build();
        Facultad derecho = Facultad.builder().nombre("Derecho").build();
        Facultad economia = Facultad.builder().nombre("Economía").build();
        Facultad letras = Facultad.builder().nombre("Letras").build();

        facultadService.saveFacultad(ingenieria);
        facultadService.saveFacultad(medicina);
        facultadService.saveFacultad(derecho);
        facultadService.saveFacultad(economia);
        facultadService.saveFacultad(letras);

        // ---------- Estudiantes ----------
        crearEstudiante("Juan", "Rivero", "Fernández", Genero.HOMBRE,
                LocalDate.of(1999, 2, 15), ingenieria,
                Set.of("434343434", "343223411"),
                Set.of("tyte22@gmail.com", "huodtyin@gmail.com"));

        crearEstudiante("María", "López", "García", Genero.MUJER,
                LocalDate.of(2001, 9, 10), medicina,
                Set.of("600123456"),
                Set.of("maria.lopez@gmail.com"));

        crearEstudiante("Carlos", "Martínez", "Ruiz", Genero.HOMBRE,
                LocalDate.of(2003, 1, 20), derecho,
                Set.of("611987654", "622456789"),
                Set.of("cmartinez.99@hotmail.com"));

        crearEstudiante("Alex", "Gómez", "Sánchez", Genero.OTRO,
                LocalDate.of(2005, 10, 5), economia,
                Set.of("633112233"),
                Set.of("alex.gs@outlook.com", "alex_dev@gmail.com"));

        crearEstudiante("Lucía", "Díaz", "Velasco", Genero.MUJER,
                LocalDate.of(2002, 3, 12), letras,
                Set.of("644556677", "655889900"),
                Set.of("lucia.dv@universidad.edu", "luci_diaz@gmail.com"));

        // ---------- Profesores: dos por cada facultad ----------
        crearProfesor("Andrés", "Molina", "Serrano", Genero.HOMBRE,
                LocalDate.of(2004, 9, 1), ingenieria, "5150.00");
        crearProfesor("Beatriz", "Campos", "Iglesias", Genero.MUJER,
                LocalDate.of(2011, 2, 14), ingenieria, "4680.50");

        crearProfesor("Elena", "Vidal", "Marín", Genero.MUJER,
                LocalDate.of(2009, 3, 23), medicina, "6220.00");
        crearProfesor("Hugo", "Pascual", "Reyes", Genero.HOMBRE,
                LocalDate.of(2017, 10, 2), medicina, "3890.00");

        crearProfesor("Irene", "Salas", "Cordero", Genero.MUJER,
                LocalDate.of(1999, 11, 8), derecho, "5940.75");
        crearProfesor("Marcos", "Herrera", "Gil", Genero.HOMBRE,
                LocalDate.of(2013, 5, 19), derecho, "4310.00");

        crearProfesor("Nuria", "Prieto", "Domínguez", Genero.MUJER,
                LocalDate.of(2016, 6, 27), economia, "3725.00");
        crearProfesor("Óscar", "Fuentes", "Barroso", Genero.HOMBRE,
                LocalDate.of(2006, 1, 9), economia, "5480.00");

        crearProfesor("Raquel", "Montes", "Aguilar", Genero.MUJER,
                LocalDate.of(2003, 4, 30), letras, "5060.00");
        crearProfesor("Tomás", "Aranda", "Peralta", Genero.HOMBRE,
                LocalDate.of(2019, 9, 16), letras, "3540.25");
    }

    private void crearEstudiante(String nombre, String apellido1, String apellido2,
            Genero genero, LocalDate fechaMatricula, Facultad facultad,
            Set<String> telefonos, Set<String> correos) {

        Estudiante estudiante = Estudiante.builder()
                .nombre(nombre)
                .primerApellido(apellido1)
                .segundoApellido(apellido2)
                .genero(genero)
                .fechaMatricula(fechaMatricula)
                .facultad(facultad)
                .telefonos(telefonos.stream()
                        .map(t -> Telefono.builder().numero(t).build())
                        .collect(java.util.stream.Collectors.toSet()))
                .correos(correos.stream()
                        .map(c -> Correo.builder().email(c).build())
                        .collect(java.util.stream.Collectors.toSet()))
                .build();

        estudiante.getTelefonos().forEach(t -> t.setEstudiante(estudiante));
        estudiante.getCorreos().forEach(c -> c.setEstudiante(estudiante));
        estudianteService.saveEstudiante(estudiante);
    }

    private void crearProfesor(String nombre, String apellido1, String apellido2,
            Genero genero, LocalDate fechaAlta, Facultad facultad, String salario) {

        Profesor profesor = Profesor.builder()
                .nombre(nombre)
                .primerApellido(apellido1)
                .segundoApellido(apellido2)
                .genero(genero)
                .fechaAlta(fechaAlta)
                .facultad(facultad)
                .salario(new BigDecimal(salario))
                .build();

        profesorService.saveProfesor(profesor);
    }

}
