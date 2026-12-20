package org.alixar.daw2.veterinaria.controller;

import jakarta.validation.Valid;
import org.alixar.daw2.veterinaria.entities.Consultorio;
import org.alixar.daw2.veterinaria.entities.Veterinario;
import org.alixar.daw2.veterinaria.repository.ConsultorioRepository;
import org.alixar.daw2.veterinaria.repository.VeterinarioRepository;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.context.MessageSource;
import org.springframework.dao.DataAccessException;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.validation.BindingResult;
import org.springframework.web.bind.annotation.*;
import org.springframework.web.servlet.mvc.support.RedirectAttributes;
import org.alixar.daw2.veterinaria.specifications.VeterinarioSpecifications;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.PageRequest;
import org.springframework.data.domain.Pageable;
import org.springframework.data.domain.Sort;
import org.springframework.data.jpa.domain.Specification;

import java.util.List;
import java.util.Locale;
import java.util.Optional;

/**
 * Controlador de los veterinarios. Gestiona el listado, el alta y la edición (con el mismo formulario)
 * y la eliminación de veterinarios bajo la ruta `/vets`. El consultorio se elige con un desplegable.
 */
@Controller
@RequestMapping("/vets")
public class VeterinarioController {

    @Autowired
    private VeterinarioRepository veterinarioRepository;

    @Autowired
    private ConsultorioRepository consultorioRepository;

    @Autowired
    private MessageSource messageSource;

    /**
     * Muestra el listado de veterinarios ordenado, paginado y filtrado por nombre y consultorio.
     */
    @GetMapping
    public String listVeterinarios(
            @RequestParam(required = false) Long veterinarioId,
            @RequestParam(required = false) Long consultorioId,
            @RequestParam(defaultValue = "nombre") String sortField,
            @RequestParam(defaultValue = "asc") String sortDir,
            @RequestParam(defaultValue = "0") int page,
            @RequestParam(defaultValue = "10") int size,
            Model model, Locale locale) {
        Page<Veterinario> pageVeterinarios = null;
        try {
            Sort sort = Sort.by(Sort.Direction.fromString(sortDir), sortField);
            Pageable pageable = PageRequest.of(page, size, sort);
            Specification<Veterinario> spec = VeterinarioSpecifications.hasId(veterinarioId)
                    .and(VeterinarioSpecifications.hasConsultorio(consultorioId));
            pageVeterinarios = veterinarioRepository.findAll(spec, pageable);
            // Con un veterinario elegido, el desplegable de consultorios solo ofrece los suyos
            model.addAttribute("listConsultorios", (veterinarioId == null)
                    ? consultorioRepository.findAll()
                    : consultorioRepository.findConsultoriosDeVeterinario(veterinarioId));
            model.addAttribute("listVeterinarios", veterinarioRepository.findAll());
        } catch (DataAccessException e) {
            model.addAttribute("errorMessage", messageSource.getMessage("msg.vet-controller.list.error", null, locale));
        }
        model.addAttribute("pageVeterinarios", pageVeterinarios);
        model.addAttribute("veterinarioId", veterinarioId);
        model.addAttribute("consultorioId", consultorioId);
        model.addAttribute("sortField", sortField);
        model.addAttribute("sortDir", sortDir);
        return "vets/vets";
    }

    /**
     * Muestra el formulario vacío para crear un veterinario.
     */
    @GetMapping("/new")
    public String showNewForm(Model model) {
        Veterinario veterinario = new Veterinario();
        veterinario.setConsultorio(new Consultorio()); // Necesario para enlazar el <select> con consultorio.id
        model.addAttribute("veterinario", veterinario);
        model.addAttribute("listConsultorios", consultorioRepository.findAll()); // Consultorios para rellenar el <select>
        return "vets/vets-form"; // Nombre de la plantilla Thymeleaf para el formulario
    }

    /**
     * Muestra el mismo formulario con los datos de un veterinario existente para editarlo.
     */
    @GetMapping("/edit")
    public String showEditForm(@RequestParam("id") Long id, Model model,
                               RedirectAttributes redirectAttributes, Locale locale) {
        try {
            Optional<Veterinario> veterinario = veterinarioRepository.findById(id);
            if (veterinario.isEmpty()) {
                redirectAttributes.addFlashAttribute("errorMessage", messageSource.getMessage("msg.vet-controller.edit.notFound", null, locale));
                return "redirect:/vets";
            }
            model.addAttribute("veterinario", veterinario.get());
            model.addAttribute("listConsultorios", consultorioRepository.findAll());
        } catch (DataAccessException e) {
            redirectAttributes.addFlashAttribute("errorMessage", messageSource.getMessage("msg.vet-controller.edit.error", null, locale));
            return "redirect:/vets";
        }
        return "vets/vets-form";
    }

    /**
     * Inserta un veterinario nuevo. Si hay errores (validación, nombre duplicado o consultorio ya asignado)
     * devuelve el formulario con los datos escritos y los avisos correspondientes.
     */
    @PostMapping("/insert")
    public String insertVeterinario(@Valid @ModelAttribute("veterinario") Veterinario veterinario, BindingResult result,
                                    RedirectAttributes redirectAttributes, Model model, Locale locale) {
        try {
            if (veterinario.getNombre() != null) {
                veterinario.setNombre(veterinario.getNombre().trim());
                if (!result.hasFieldErrors("nombre") && veterinarioRepository.existsVeterinarioByNombre(veterinario.getNombre())) {
                    result.rejectValue("nombre", "msg.vet.nombre.exists");
                }
            }
            if (veterinario.getConsultorio() == null || veterinario.getConsultorio().getId() == null) {
                result.rejectValue("consultorio", "msg.vet.consultorio.notNull");
            } else {
                Optional<Consultorio> consultorio = consultorioRepository.findById(veterinario.getConsultorio().getId());
                if (consultorio.isEmpty()) {
                    result.rejectValue("consultorio", "msg.vet.consultorio.notNull");
                } else {
                    veterinario.setConsultorio(consultorio.get());
                    if (veterinarioRepository.existsVeterinarioByConsultorioId(consultorio.get().getId())) {
                        result.rejectValue("consultorio", "msg.vet.consultorio.exists");
                    }
                }
            }
            if (result.hasErrors()) {
                model.addAttribute("listConsultorios", consultorioRepository.findAll()); // El <select> necesita los consultorios
                return "vets/vets-form"; // Devuelve el formulario para mostrar los errores sin perder los datos
            }
            veterinarioRepository.save(veterinario);
        } catch (DataAccessException e) {
            redirectAttributes.addFlashAttribute("errorMessage", messageSource.getMessage("msg.vet-controller.insert.error", null, locale));
        }
        return "redirect:/vets"; // Redirigir a la lista de veterinarios
    }

    /**
     * Actualiza un veterinario existente. Si hay errores devuelve el formulario con los datos escritos.
     */
    @PostMapping("/update")
    public String updateVeterinario(@Valid @ModelAttribute("veterinario") Veterinario veterinario, BindingResult result,
                                    RedirectAttributes redirectAttributes, Model model, Locale locale) {
        try {
            if (veterinario.getNombre() != null) {
                veterinario.setNombre(veterinario.getNombre().trim());
                if (!result.hasFieldErrors("nombre") && veterinarioRepository.existsVeterinarioByNombreAndNotId(veterinario.getNombre(), veterinario.getId())) {
                    result.rejectValue("nombre", "msg.vet.nombre.exists");
                }
            }
            if (veterinario.getConsultorio() == null || veterinario.getConsultorio().getId() == null) {
                result.rejectValue("consultorio", "msg.vet.consultorio.notNull");
            } else {
                Optional<Consultorio> consultorio = consultorioRepository.findById(veterinario.getConsultorio().getId());
                if (consultorio.isEmpty()) {
                    result.rejectValue("consultorio", "msg.vet.consultorio.notNull");
                } else {
                    veterinario.setConsultorio(consultorio.get());
                    if (veterinarioRepository.existsVeterinarioByConsultorioIdAndNotId(consultorio.get().getId(), veterinario.getId())) {
                        result.rejectValue("consultorio", "msg.vet.consultorio.exists");
                    }
                }
            }
            if (result.hasErrors()) {
                model.addAttribute("listConsultorios", consultorioRepository.findAll());
                return "vets/vets-form";
            }
            veterinarioRepository.save(veterinario);
        } catch (DataAccessException e) {
            redirectAttributes.addFlashAttribute("errorMessage", messageSource.getMessage("msg.vet-controller.update.error", null, locale));
        }
        return "redirect:/vets";
    }

    /**
     * Elimina un veterinario y vuelve al listado. Si tiene consultas asociadas la base de datos
     * lo impide y se muestra un aviso.
     */
    @PostMapping("/delete")
    public String deleteVeterinario(@RequestParam("id") Long id, RedirectAttributes redirectAttributes, Locale locale) {
        try {
            veterinarioRepository.deleteById(id);
        } catch (DataAccessException e) {
            redirectAttributes.addFlashAttribute("errorMessage", messageSource.getMessage("msg.vet-controller.delete.error", null, locale));
        }
        return "redirect:/vets";
    }
}
