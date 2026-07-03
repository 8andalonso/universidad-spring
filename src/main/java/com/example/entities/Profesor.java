package com.example.entities;

import java.io.Serializable;
import java.math.BigDecimal;
import java.time.LocalDate;

import org.springframework.format.annotation.DateTimeFormat;

import com.example.models.Genero;

import jakarta.persistence.Column;
import jakarta.persistence.Entity;
import jakarta.persistence.EnumType;
import jakarta.persistence.Enumerated;
import jakarta.persistence.FetchType;
import jakarta.persistence.GeneratedValue;
import jakarta.persistence.GenerationType;
import jakarta.persistence.Id;
import jakarta.persistence.JoinColumn;
import jakarta.persistence.ManyToOne;
import jakarta.persistence.Table;
import jakarta.validation.constraints.Digits;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.PastOrPresent;
import jakarta.validation.constraints.Pattern;
import jakarta.validation.constraints.PositiveOrZero;
import jakarta.validation.constraints.Size;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Getter;
import lombok.NoArgsConstructor;
import lombok.Setter;
import lombok.ToString;

/**
 * Entidad Profesor: genera la tabla "profesores".
 * Un profesor pertenece obligatoriamente a una facultad (relacion N:1).
 */
@Entity
@Table(name = "profesores")
@NoArgsConstructor
@AllArgsConstructor
@Getter
@Setter
@ToString(exclude = "facultad")
@Builder
public class Profesor implements Serializable {

    private static final long serialVersionUID = 1L;

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private int id;

    @NotBlank(message = "El nombre es obligatorio")
    @Size(min = 3, max = 30, message = "El nombre debe tener entre 3 y 30 caracteres")
    @Pattern(regexp = "^[A-ZÁÉÍÓÚÑ][a-záéíóúñ]+(\s[A-ZÁÉÍÓÚÑ][a-záéíóúñ]+)*$",
            message = "Cada palabra debe empezar por mayúscula e ir separada por un único espacio")
    private String nombre;

    @NotBlank(message = "El primer apellido es obligatorio")
    @Size(min = 3, max = 30, message = "El apellido debe tener entre 3 y 30 caracteres")
    @Pattern(regexp = "^[A-ZÁÉÍÓÚÑ][a-záéíóúñ]+(\s[A-ZÁÉÍÓÚÑ][a-záéíóúñ]+)*$",
            message = "Cada palabra debe empezar por mayúscula e ir separada por un único espacio")
    private String primerApellido;

    // El segundo apellido es opcional
    @Size(max = 30, message = "El apellido debe tener menos de 30 caracteres")
    @Pattern(regexp = "^(|([A-ZÁÉÍÓÚÑ][a-záéíóúñ]{2,}(\s[A-ZÁÉÍÓÚÑ][a-záéíóúñ]+)*))$",
            message = "Cada palabra debe empezar por mayúscula, con un mínimo de 3 caracteres")
    private String segundoApellido;

    @Enumerated(EnumType.STRING)
    @Column(name = "genero")
    private Genero genero;

    @DateTimeFormat(pattern = "yyyy-MM-dd")
    @PastOrPresent(message = "La fecha de alta debe ser anterior o igual a la actual")
    private LocalDate fechaAlta;

    @PositiveOrZero(message = "El salario no puede ser negativo")
    @Digits(integer = 8, fraction = 2, message = "El salario admite un máximo de 2 decimales")
    private BigDecimal salario;

    /**
     * Requisito del enunciado: no puede existir un profesor sin facultad,
     * y un profesor solo trabaja en una facultad (optional = false + nullable = false).
     */
    @NotNull(message = "El profesor debe pertenecer a una facultad")
    @ManyToOne(fetch = FetchType.LAZY, optional = false)
    @JoinColumn(name = "facultad_id", nullable = false)
    private Facultad facultad;

    // Nombre del archivo de imagen guardado en static/imagenes
    private String foto;

}
