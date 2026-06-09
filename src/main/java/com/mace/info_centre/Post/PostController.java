package com.mace.info_centre.Post;

import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.web.bind.annotation.*;
import org.springframework.web.multipart.MultipartFile;

import java.io.IOException;
import java.nio.file.*;
import java.util.List;
import java.util.Optional;

@Controller
public class PostController {

    private final PostRepository postRepository;

    // Folder na Twoim komputerze, gdzie będą zapisywać się grafiki z bloga
    private final String UPLOAD_DIR = System.getProperty("user.dir") + "/src/main/resources/static/images/";

    // Konstruktor, przez który Spring wstrzykuje repozytorium
    public PostController(PostRepository postRepository) {
        this.postRepository = postRepository;
    }

    // ==========================================
    // SEKCJA DLA GOŚCIA (PUBLICZNA)
    // ==========================================

    // Strona główna z listą wszystkich postów (najnowsze na górze)
    @GetMapping("/")
    public String homePage(Model model) {
        List<Post> posts = postRepository.findAllByOrderByCreatedAtDesc();
        model.addAttribute("posts", posts);
        return "index"; // wskaże na index.html w templates
    }

    // Widok pojedynczego posta + zliczanie wyświetleń
    @GetMapping("/post/{id}")
    public String viewPost(@PathVariable Long id, Model model) {
        Optional<Post> postOpt = postRepository.findById(id);

        if (postOpt.isPresent()) {
            Post post = postOpt.get();
            post.incrementViews(); // Zwiększamy licznik wyświetleń (Twoje wymaganie!)
            postRepository.save(post); // Zapisujemy zaktualizowany licznik w bazie

            model.addAttribute("post", post);
            return "post/one-post-view"; // wskaże na post-details.html
        }

        return "redirect:/"; // Jeśli post nie istnieje, wróć na główną
    }

    // Obsługa polubień (Lajków) przez gościa
    @PostMapping("/post/{id}/like")
    public String likePost(@PathVariable Long id) {
        postRepository.findById(id).ifPresent(post -> {
            post.incrementLikes();
            postRepository.save(post);
        });
        return "redirect:/post/" + id;
    }

    // ==========================================
    // SEKCJA DLA ADMINA (PANEL KONTROLNY)
    // ==========================================

    // Wyświetlenie formularza dodawania posta w panelu admina
    @GetMapping("/admin/post/add")
    public String addPostForm(Model model) {
        model.addAttribute("post", new Post());
        return "post/admin-add-post"; // wskaże na admin-add-admin-add-post.html
    }

    // Przetwarzanie formularza: odbiór tekstów i wgrywanie grafiki na dysk
    @PostMapping("/admin/post/add")
    public String savePost(@ModelAttribute Post post,
                           @RequestParam("imageFile") MultipartFile file) {

        if (!file.isEmpty()) {
            try {
                // Tworzymy folder na zdjęcia, jeśli jeszcze nie istnieje
                Path uploadPath = Paths.get(UPLOAD_DIR);
                if (!Files.exists(uploadPath)) {
                    Files.createDirectories(uploadPath);
                }

                // Unikalna nazwa pliku, żeby obrazki się nie nadpisywały (np. 1627384_foto.jpg)
                String fileName = System.currentTimeMillis() + "_" + file.getOriginalFilename();
                Path filePath = uploadPath.resolve(fileName);

                // Fizyczne zapisanie pliku na dysku serwera
                Files.copy(file.getInputStream(), filePath, StandardCopyOption.REPLACE_EXISTING);

                // W bazie danych zapisujemy tylko relatywną ścieżkę do wyświetlenia w HTML
                post.setImagePath("/images/" + fileName);

            } catch (IOException e) {
                e.printStackTrace(); // W razie błędu z dyskiem wypisz logi
            }
        }

        postRepository.save(post); // Zapisujemy cały nowy post w bazie
        return "redirect:/admin/dash"; // Przekierowanie do statystyk/panelu po sukcesie
    }

    @PostMapping("/admin/post/save")
    public String savePost(@ModelAttribute("post") Post post){
        postRepository.save(post);
        return "redirect:/admin/dash";
    }
}