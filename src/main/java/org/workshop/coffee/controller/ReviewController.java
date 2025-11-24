package org.workshop.coffee.controller;

import org.workshop.coffee.domain.Person;
import org.workshop.coffee.domain.Product;
import org.workshop.coffee.domain.Review;
import org.workshop.coffee.service.PersonService;
import org.workshop.coffee.service.ProductService;
import org.workshop.coffee.service.ReviewService;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.validation.BindingResult;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.servlet.mvc.support.RedirectAttributes;

import javax.validation.Valid;
import java.security.Principal;

@Controller
@RequestMapping("/reviews")
public class ReviewController {

    @Autowired
    private ReviewService reviewService;

    @Autowired
    private ProductService productService;

    @Autowired
    private PersonService personService;

    @GetMapping("/product/{productId}")
    public String showProductReviews(@PathVariable Long productId, Model model) {
        Product product = productService.getProduct(productId);
        if (product == null) {
            return "redirect:/";
        }
        
        model.addAttribute("product", product);
        model.addAttribute("reviews", reviewService.getReviewsByProduct(productId));
        model.addAttribute("averageRating", reviewService.getAverageRatingByProduct(productId));
        return "review/list";
    }

    @GetMapping("/add/{productId}")
    public String showReviewAdd(@PathVariable Long productId, Model model, Principal principal) {
        if (principal == null) {
            return "redirect:/login";
        }

        Product product = productService.getProduct(productId);
        if (product == null) {
            return "redirect:/";
        }

        Review review = new Review();
        review.setProduct(product);
        model.addAttribute("review", review);
        model.addAttribute("product", product);
        return "review/add";
    }

    @PostMapping("/add/{productId}")
    public String saveReview(@PathVariable Long productId, 
                            @Valid Review review, 
                            BindingResult result, 
                            Model model,
                            Principal principal,
                            RedirectAttributes redirectAttributes) {
        if (principal == null) {
            return "redirect:/login";
        }

        Product product = productService.getProduct(productId);
        if (product == null) {
            return "redirect:/";
        }

        if (result.hasErrors()) {
            model.addAttribute("product", product);
            return "review/add";
        }

        Person reviewer = personService.findByUsername(principal.getName());
        review.setProduct(product);
        review.setReviewer(reviewer);

        reviewService.save(review);
        redirectAttributes.addFlashAttribute("message", "Your review has been submitted successfully.");
        return "redirect:/reviews/product/" + productId;
    }

    @GetMapping("/edit/{id}")
    public String showReviewEdit(@PathVariable Long id, Model model, Principal principal) {
        if (principal == null) {
            return "redirect:/login";
        }

        Review review = reviewService.getReview(id);
        if (review == null) {
            return "redirect:/";
        }

        // Check if the current user is the reviewer
        Person currentUser = personService.findByUsername(principal.getName());
        if (!review.getReviewer().getId().equals(currentUser.getId())) {
            return "redirect:/";
        }

        model.addAttribute("review", review);
        model.addAttribute("product", review.getProduct());
        return "review/edit";
    }

    @PostMapping("/edit/{id}")
    public String updateReview(@PathVariable Long id,
                              @Valid Review review,
                              BindingResult result,
                              Model model,
                              Principal principal,
                              RedirectAttributes redirectAttributes) {
        if (principal == null) {
            return "redirect:/login";
        }

        Review existingReview = reviewService.getReview(id);
        if (existingReview == null) {
            return "redirect:/";
        }

        // Check if the current user is the reviewer
        Person currentUser = personService.findByUsername(principal.getName());
        if (!existingReview.getReviewer().getId().equals(currentUser.getId())) {
            return "redirect:/";
        }

        if (result.hasErrors()) {
            model.addAttribute("product", existingReview.getProduct());
            return "review/edit";
        }

        existingReview.setRating(review.getRating());
        existingReview.setComment(review.getComment());

        reviewService.save(existingReview);
        redirectAttributes.addFlashAttribute("message", "Your review has been updated successfully.");
        return "redirect:/reviews/product/" + existingReview.getProduct().getId();
    }

    @GetMapping("/delete/{id}")
    public String deleteReview(@PathVariable Long id, Principal principal, RedirectAttributes redirectAttributes) {
        if (principal == null) {
            return "redirect:/login";
        }

        Review review = reviewService.getReview(id);
        if (review == null) {
            return "redirect:/";
        }

        // Check if the current user is the reviewer
        Person currentUser = personService.findByUsername(principal.getName());
        if (!review.getReviewer().getId().equals(currentUser.getId())) {
            return "redirect:/";
        }

        Long productId = review.getProduct().getId();
        reviewService.delete(id);
        redirectAttributes.addFlashAttribute("message", "Your review has been deleted successfully.");
        return "redirect:/reviews/product/" + productId;
    }
}

