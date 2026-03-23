package com.travel.bookingopsportal.controller;

import com.travel.bookingopsportal.model.BookingNotice;
import com.travel.bookingopsportal.model.NoticeVisibility;
import com.travel.bookingopsportal.model.UserRole;
import com.travel.bookingopsportal.repository.BookingAgentAccountRepository;
import com.travel.bookingopsportal.service.NoticeService;
import org.springframework.security.core.Authentication;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.ModelAttribute;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;

@Controller
public class NoticeController {

    private final NoticeService noticeService;
    private final BookingAgentAccountRepository bookingAgentAccountRepository;

    public NoticeController(NoticeService noticeService, BookingAgentAccountRepository bookingAgentAccountRepository) {
        this.noticeService = noticeService;
        this.bookingAgentAccountRepository = bookingAgentAccountRepository;
    }

    @GetMapping("/notices")
    public String listNotices(Authentication authentication, Model model) {
        var account = bookingAgentAccountRepository.findByEmail(authentication.getName()).orElseThrow();
        model.addAttribute("notices", noticeService.findVisibleNotices(account.getRole()));
        model.addAttribute("isAdmin", account.getRole() == UserRole.ADMINISTRATOR);
        return "notices/list";
    }

    @GetMapping("/notices/{id}")
    public String noticeDetails(@PathVariable Long id, Authentication authentication, Model model) {
        var account = bookingAgentAccountRepository.findByEmail(authentication.getName()).orElseThrow();
        BookingNotice notice = noticeService.findById(id);

        if (account.getRole() == UserRole.BOOKING_AGENT && notice.getVisibility() == NoticeVisibility.ADMINISTRATOR_ONLY) {
            return "redirect:/notices";
        }

        model.addAttribute("notice", notice);
        model.addAttribute("isAdmin", account.getRole() == UserRole.ADMINISTRATOR);
        return "notices/details";
    }

    @GetMapping("/admin/notices/new")
    public String createForm(Model model) {
        BookingNotice notice = new BookingNotice();
        notice.setVisibility(NoticeVisibility.ALL);
        model.addAttribute("isAdmin", true);
        model.addAttribute("notice", notice);
        model.addAttribute("visibilities", NoticeVisibility.values());
        model.addAttribute("formTitle", "Create Notice");
        model.addAttribute("formAction", "/admin/notices");
        return "notices/form";
    }

    @PostMapping("/admin/notices")
    public String createNotice(@ModelAttribute BookingNotice notice, Authentication authentication) {
        var account = bookingAgentAccountRepository.findByEmail(authentication.getName()).orElseThrow();
        noticeService.save(notice, account.getFullName());
        return "redirect:/notices";
    }

    @GetMapping("/admin/notices/{id}/edit")
    public String editForm(@PathVariable Long id, Model model) {
        model.addAttribute("isAdmin", true);
        model.addAttribute("notice", noticeService.findById(id));
        model.addAttribute("visibilities", NoticeVisibility.values());
        model.addAttribute("formTitle", "Edit Notice");
        model.addAttribute("formAction", "/admin/notices/" + id + "/edit");
        return "notices/form";
    }

    @PostMapping("/admin/notices/{id}/edit")
    public String editNotice(@PathVariable Long id, @ModelAttribute BookingNotice notice, Authentication authentication) {
        var account = bookingAgentAccountRepository.findByEmail(authentication.getName()).orElseThrow();
        BookingNotice existing = noticeService.findById(id);
        existing.setTitle(notice.getTitle());
        existing.setCategory(notice.getCategory());
        existing.setSummary(notice.getSummary());
        existing.setVisibility(notice.getVisibility());
        existing.setContent(notice.getContent());
        noticeService.save(existing, account.getFullName());
        return "redirect:/notices/" + id;
    }

    @PostMapping("/admin/notices/{id}/delete")
    public String deleteNotice(@PathVariable Long id) {
        noticeService.deleteById(id);
        return "redirect:/notices";
    }
}
