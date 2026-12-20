package org.alixar.daw2.veterinaria.controller;

import jakarta.validation.Valid;
import org.alixar.daw2.veterinaria.entities.Consulta;
import org.alixar.daw2.veterinaria.entities.Mascota;
import org.alixar.daw2.veterinaria.entities.Veterinario;
import org.alixar.daw2.veterinaria.repository.ConsultaRepository;
import org.alixar.daw2.veterinaria.repository.MascotaRepository;
import org.alixar.daw2.veterinaria.repository.TratamientoRepository;
import org.alixar.daw2.veterinaria.repository.VeterinarioRepository;
import org.alixar.daw2.veterinaria.specifications.ConsultaSpecifications;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.context.MessageSource;
import org.springframework.dao.DataAccessException;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.validation.BindingResult;
import org.springframework.web.bind.annotation.*;
import org.springframework.web.servlet.mvc.support.RedirectAttributes;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.PageRequest;
import org.springframework.data.domain.Pageable;
import org.springframework.data.domain.Sort;
import org.springframework.data.jpa.domain.Specification;

import java.util.ArrayList;
import java.util.List;
import java.util.Locale;
import java.util.Optional;

/**
 * Controlador de las consultas. Gestiona el listado, el alta y la edición (con el mismo formulario)
 * y la eliminación de consultas bajo la ruta `/consultations`. La mascota y el veterinario se eligen con
 * desplegables y los tratamientos con casillas de verificación (`tratamientosIds`).
 */
@Controller
@RequestMapping("/consultations")
public class ConsultaController {

    @Autowired
    private ConsultaRepository consultaRepository;

    @Autowired
    private MascotaRepository mascotaRepository;

    @Autowired
    private VeterinarioRepository veterinarioRepository;

    @Autowired
    private TratamientoRepository tratamientoRepository;

    @Autowired
    private MessageSource messageSource;

    /**
     * Muestra el listado de consultas ordenado, paginado y filtrado por mascota, veterinario y urgencia.
     */
    @GetMapping
    public String listConsultas(
            @RequestParam(required = false) Long mascotaId,
            @RequestParam(required = false) Long veterinarioId,
            @RequestParam(required = false) Boolean urgente,
            @RequestParam(defaultValue = "fechaHora") String sortField,
            @RequestParam(defaultValue = "asc") String sortDir,
            @RequestParam(defaultValue = "0") int page,
            @RequestParam(defaultValue = "10") int size,
            Model model, Locale locale) {
        Page<Consulta> pageConsultas = null;
        try {
            Sort sort = Sort.by(Sort.Direction.fromString(sortDir), sortField);
            Pageable pageable = PageRequest.of(page, size, sort);
            Specification<Consulta> spec = ConsultaSpecifications.hasMascota(mascotaId)
                    .and(ConsultaSpecifications.hasVeterinario(veterinarioId))
                    .and(ConsultaSpecifications.isUrgente(urgente));
            pageConsultas = consultaRepository.findAll(spec, pageable);

            // Las opciones de mascota y veterinario se limitan entre sí:
            // con un veterinario elegido, solo salen sus mascotas; con una mascota elegida, solo sus veterinarios.
            List<Mascota> listMascotas = (veterinarioId == null)
                    ? mascotaRepository.findAll()
                    : mascotaRepository.findMascotasConConsultaDeVeterinario(veterinarioId);
            List<Veterinario> listVeterinarios = (mascotaId == null)
                    ? veterinarioRepository.findAll()
                    : veterinarioRepository.findVeterinariosConConsultaDeMascota(mascotaId);
            model.addAttribute("listMascotas", listMascotas);
            model.addAttribute("listVeterinarios", listVeterinarios);
            // El desplegable de urgente solo ofrece Sí / No si existen consultas así
            // para la mascota (y veterinario) elegidos
            Specification<Consulta> base = ConsultaSpecifications.hasMascota(mascotaId)
                    .and(ConsultaSpecifications.hasVeterinario(veterinarioId));
            model.addAttribute("haySi", consultaRepository.count(base.and(ConsultaSpecifications.isUrgente(true))) > 0);
            model.addAttribute("hayNo", consultaRepository.count(base.and(ConsultaSpecifications.isUrgente(false))) > 0);
        } catch (DataAccessException e) {
            model.addAttribute("errorMessage", messageSource.getMessage("msg.consultation-controller.list.error", null, locale));
        }
        model.addAttribute("pageConsultas", pageConsultas);
        model.addAttribute("mascotaId", mascotaId);
        model.addAttribute("veterinarioId", veterinarioId);
        model.addAttribute("urgente", urgente);
        model.addAttribute("sortField", sortField);
        model.addAttribute("sortDir", sortDir);
        return "consultations/consultations";
    }
    /**
     * Muestra el formulario vacío para crear una consulta.
     */
    @GetMapping("/new")
    public String showNewForm(Model model) {
        Consulta consulta = new Consulta();
        consulta.setMascota(new Mascota()); // Necesario para enlazar el <select> con mascota.id
        consulta.setVeterinario(new Veterinario()); // Necesario para enlazar el <select> con veterinario.id
        model.addAttribute("consulta", consulta);
        model.addAttribute("listMascotas", mascotaRepository.findAll());
        model.addAttribute("listVeterinarios", veterinarioRepository.findAll());
        model.addAttribute("listTratamientos", tratamientoRepository.findAll()); // Para las casillas de verificación
        return "consultations/consultations-form"; // Nombre de la plantilla Thymeleaf para el formulario
    }

    /**
     * Muestra el mismo formulario con los datos de una consulta existente para editarla.
     */
    @GetMapping("/edit")
    public String showEditForm(@RequestParam("id") Long id, Model model,
                               RedirectAttributes redirectAttributes, Locale locale) {
        try {
            Optional<Consulta> consulta = consultaRepository.findById(id);
            if (consulta.isEmpty()) {
                redirectAttributes.addFlashAttribute("errorMessage", messageSource.getMessage("msg.consultation-controller.edit.notFound", null, locale));
                return "redirect:/consultations";
            }
            model.addAttribute("consulta", consulta.get());
            model.addAttribute("listMascotas", mascotaRepository.findAll());
            model.addAttribute("listVeterinarios", veterinarioRepository.findAll());
            model.addAttribute("listTratamientos", tratamientoRepository.findAll());
        } catch (DataAccessException e) {
            redirectAttributes.addFlashAttribute("errorMessage", messageSource.getMessage("msg.consultation-controller.edit.error", null, locale));
            return "redirect:/consultations";
        }
        return "consultations/consultations-form";
    }

    /**
     * Inserta una consulta nueva. Si hay errores devuelve el formulario con los datos escritos
     * (incluidos los tratamientos marcados) y los avisos correspondientes.
     */
    @PostMapping("/insert")
    public String insertConsulta(@Valid @ModelAttribute("consulta") Consulta consulta, BindingResult result,
                                 @RequestParam(value = "tratamientosIds", required = false) List<Long> tratamientosIds,
                                 RedirectAttributes redirectAttributes, Model model, Locale locale) {
        try {
            // Tratamientos marcados en el formulario (si no se marca ninguno, la lista queda vacía)
            consulta.setTratamientos(tratamientosIds == null ? new ArrayList<>() : tratamientoRepository.findAllById(tratamientosIds));
            if (consulta.getMascota() == null || consulta.getMascota().getId() == null) {
                result.rejectValue("mascota", "msg.consultation.mascota.notNull");
            } else {
                Optional<Mascota> mascota = mascotaRepository.findById(consulta.getMascota().getId());
                if (mascota.isEmpty()) {
                    result.rejectValue("mascota", "msg.consultation.mascota.notNull");
                } else {
                    consulta.setMascota(mascota.get());
                }
            }
            if (consulta.getVeterinario() == null || consulta.getVeterinario().getId() == null) {
                result.rejectValue("veterinario", "msg.consultation.veterinario.notNull");
            } else {
                Optional<Veterinario> veterinario = veterinarioRepository.findById(consulta.getVeterinario().getId());
                if (veterinario.isEmpty()) {
                    result.rejectValue("veterinario", "msg.consultation.veterinario.notNull");
                } else {
                    consulta.setVeterinario(veterinario.get());
                }
            }
            if (result.hasErrors()) {
                model.addAttribute("listMascotas", mascotaRepository.findAll());
                model.addAttribute("listVeterinarios", veterinarioRepository.findAll());
                model.addAttribute("listTratamientos", tratamientoRepository.findAll());
                return "consultations/consultations-form"; // Devuelve el formulario sin perder los datos
            }
            consultaRepository.save(consulta);
        } catch (DataAccessException e) {
            redirectAttributes.addFlashAttribute("errorMessage", messageSource.getMessage("msg.consultation-controller.insert.error", null, locale));
        }
        return "redirect:/consultations"; // Redirigir a la lista de consultas
    }

    /**
     * Actualiza una consulta existente. Si hay errores devuelve el formulario con los datos escritos.
     */
    @PostMapping("/update")
    public String updateConsulta(@Valid @ModelAttribute("consulta") Consulta consulta, BindingResult result,
                                 @RequestParam(value = "tratamientosIds", required = false) List<Long> tratamientosIds,
                                 RedirectAttributes redirectAttributes, Model model, Locale locale) {
        try {
            consulta.setTratamientos(tratamientosIds == null ? new ArrayList<>() : tratamientoRepository.findAllById(tratamientosIds));
            if (consulta.getMascota() == null || consulta.getMascota().getId() == null) {
                result.rejectValue("mascota", "msg.consultation.mascota.notNull");
            } else {
                Optional<Mascota> mascota = mascotaRepository.findById(consulta.getMascota().getId());
                if (mascota.isEmpty()) {
                    result.rejectValue("mascota", "msg.consultation.mascota.notNull");
                } else {
                    consulta.setMascota(mascota.get());
                }
            }
            if (consulta.getVeterinario() == null || consulta.getVeterinario().getId() == null) {
                result.rejectValue("veterinario", "msg.consultation.veterinario.notNull");
            } else {
                Optional<Veterinario> veterinario = veterinarioRepository.findById(consulta.getVeterinario().getId());
                if (veterinario.isEmpty()) {
                    result.rejectValue("veterinario", "msg.consultation.veterinario.notNull");
                } else {
                    consulta.setVeterinario(veterinario.get());
                }
            }
            if (result.hasErrors()) {
                model.addAttribute("listMascotas", mascotaRepository.findAll());
                model.addAttribute("listVeterinarios", veterinarioRepository.findAll());
                model.addAttribute("listTratamientos", tratamientoRepository.findAll());
                return "consultations/consultations-form";
            }
            consultaRepository.save(consulta);
        } catch (DataAccessException e) {
            redirectAttributes.addFlashAttribute("errorMessage", messageSource.getMessage("msg.consultation-controller.update.error", null, locale));
        }
        return "redirect:/consultations";
    }

    /**
     * Elimina una consulta (y sus filas de la tabla `consulta_tratamiento`) y vuelve al listado.
     */
    @PostMapping("/delete")
    public String deleteConsulta(@RequestParam("id") Long id, RedirectAttributes redirectAttributes, Locale locale) {
        try {
            consultaRepository.deleteById(id);
        } catch (DataAccessException e) {
            redirectAttributes.addFlashAttribute("errorMessage", messageSource.getMessage("msg.consultation-controller.delete.error", null, locale));
        }
        return "redirect:/consultations";
    }
}
