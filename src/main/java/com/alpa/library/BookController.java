package com.alpa.library;

import org.springframework.http.ResponseEntity;
import org.springframework.http.HttpStatus;
import org.springframework.web.bind.annotation.*;
import java.util.List;

@RestController
@RequestMapping("/api/v1/books")
public class BookController {

    private final BookService service;

    public BookController(BookService service) {
        this.service = service;
    }

    // Lister tous les livres
    @GetMapping
    public List<Book> getAll() {
        return service.getAll();
    }

    // Ajouter un livre
    @PostMapping
    public ResponseEntity<?> addBook(@RequestBody Book book) {
        try {
            return ResponseEntity.status(HttpStatus.CREATED).body(service.addBook(book));
        } catch (IllegalArgumentException e) {
            return ResponseEntity.status(HttpStatus.BAD_REQUEST).body(e.getMessage());
        }
    }

    // Emprunter un livre
    @PostMapping("/{id}/borrow")
    public Book borrow(@PathVariable Long id) {
        return service.borrowBook(id);
    }

    // Rendre un livre
    @PostMapping("/{id}/return")
    public Book returnBook(@PathVariable Long id) {
        return service.returnBook(id);
    }

    // Recherche par auteur
    @GetMapping("/search")
    public List<Book> searchByAuthor(@RequestParam String author) {
        return service.findByAuthor(author);
    }

    // Lister uniquement les disponibles
    @GetMapping("/available")
    public List<Book> getAvailable() {
        return service.getAvailableBooks();
    }

    // Supprimer un livre
    @DeleteMapping("/{id}")
    @ResponseStatus(HttpStatus.NO_CONTENT)
    public void deleteBook(@PathVariable Long id) {
        service.deleteBook(id);
    }

    // Mettre à jour un livre (PUT)
    @PutMapping("/{id}")
    public Book updateBook(@PathVariable Long id, @RequestBody Book updatedBook) {
        return service.updateBook(id, updatedBook);
    }

    // Mise à jour partielle (PATCH)
    @PatchMapping("/{id}")
    public Book updateBookPartial(
            @PathVariable Long id,
            @RequestBody Book book
    ) {
        return service.updateBookPartial(id, book);
    }
}
