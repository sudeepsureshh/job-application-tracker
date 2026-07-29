package com.outbox.application;

import com.outbox.application.dto.*;
import jakarta.validation.Valid;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.validation.BindingResult;
import org.springframework.web.bind.annotation.*;
import org.springframework.web.servlet.mvc.support.RedirectAttributes;

import java.util.List;

/**
 * Server-rendered pages. Thin by design: bind, delegate, pick a template.
 *
 * Keeping every decision in ApplicationService is what makes adding a
 * @RestController later a purely additive change — same service, different
 * presentation, no logic to move.
 */
@Controller
@RequestMapping("/")
public class ApplicationController {

    private final ApplicationService service;

    public ApplicationController(ApplicationService service) {
        this.service = service;
    }

    @GetMapping
    String ledger(@RequestParam(required = false) String filter, Model model) {
        LedgerFilter active = LedgerFilter.parse(filter);

        model.addAttribute("rows", service.ledger(active));
        model.addAttribute("counts", service.counts());
        model.addAttribute("activeFilter", active);
        model.addAttribute("filters", LedgerFilter.values());
        model.addAttribute("live", service.ledger(LedgerFilter.LIVE));
        model.addAttribute("chaseFrom", QuietBand.CHASE_FROM);
        model.addAttribute("coldFrom", QuietBand.COLD_FROM);

        if (!model.containsAttribute("form")) {
            model.addAttribute("form", new NewApplicationForm());
        }
        addFormOptions(model);
        return "ledger";
    }

    @GetMapping("applications/{id}")
    String detail(@PathVariable Long id, Model model) {
        model.addAttribute("app", service.detail(id));
        return "detail";
    }

    @PostMapping("applications")
    String create(@Valid @ModelAttribute("form") NewApplicationForm form,
                  BindingResult binding,
                  Model model,
                  RedirectAttributes flash) {

        // @Valid populated `binding` from the annotations on the form.
        // No manual if-checks, and every failure carries the message we
        // wrote next to the field.
        if (binding.hasErrors()) {
            model.addAttribute("openForm", true);
            return ledger(null, model);
        }

        Long id = service.create(form);
        flash.addFlashAttribute("justSaved", id);

        // Redirect after POST, so a browser refresh does not re-submit.
        return "redirect:/";
    }

    @PostMapping("applications/{id}/status")
    String changeStatus(@PathVariable Long id,
                        @RequestParam ApplicationStatus status,
                        @RequestParam(required = false) String note) {
        service.changeStatus(id, status, note);
        return "redirect:/applications/" + id;
    }

    private void addFormOptions(Model model) {
        model.addAttribute("channels", List.of(Channel.values()));
        model.addAttribute("tiers", List.of(Tier.values()));
        model.addAttribute("workModes", List.of(WorkMode.values()));
    }
}
