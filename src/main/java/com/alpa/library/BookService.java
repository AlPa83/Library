package com.alpa.library;

import org.springframework.stereotype.Service;
import java.util.List;

@Service
public class BookService {

    private final BookRepository repository;

    public BookService(BookRepository repository) {
        this.repository = repository;
    }

    // 1. Lister tous les livres
    public List<Book> getAll() {
        return repository.findAll();
    }

    // 2. Ajouter un livre (ISBN unique)
    public Book addBook(Book book) {

        if (repository.existsByIsbn(book.getIsbn())) {
            throw new DuplicateIsbnException("ISBN déjà existant : " + book.getIsbn());
        }

        book.setAvailable(true);
        return repository.save(book);
    }

    // 3. Emprunter un livre
    public Book borrowBook(Long id) {

        Book book = repository.findById(id)
                .orElseThrow(() -> new BookNotFoundException("Livre introuvable : " + id));

        if (!book.isAvailable()) {
            throw new IllegalStateException("Le livre est déjà emprunté.");
        }

        book.setAvailable(false);
        return repository.save(book);
    }

    // 4. Rendre un livre
    public Book returnBook(Long id) {

        Book book = repository.findById(id)
                .orElseThrow(() -> new BookNotFoundException("Livre introuvable : " + id));

        if (book.isAvailable()) {
            throw new IllegalStateException("Ce livre n'est pas emprunté.");
        }

        book.setAvailable(true);
        return repository.save(book);
    }

    // 5. Rechercher par auteur
    public List<Book> findByAuthor(String author) {
        return repository.findByAuthorContainingIgnoreCase(author);
    }

    // 6. Lister uniquement les disponibles
    public List<Book> getAvailableBooks() {
        return repository.findByAvailableTrue();
    }

    // 7. Supprimer un livre
    public void deleteBook(Long id) {

        if (!repository.existsById(id)) {
            throw new BookNotFoundException("Livre introuvable : " + id);
        }

        repository.deleteById(id);
    }

    // 8. Mise à jour complète (PUT)
    public Book updateBook(Long id, Book newBook) {

        Book existing = repository.findById(id)
                .orElseThrow(() -> new BookNotFoundException("Livre introuvable : " + id));

        // contrôle d'unicité ISBN
        if (!existing.getIsbn().equals(newBook.getIsbn())
                && repository.existsByIsbn(newBook.getIsbn())) {
            throw new DuplicateIsbnException("ISBN déjà existant : " + newBook.getIsbn());
        }

        existing.setTitle(newBook.getTitle());
        existing.setAuthor(newBook.getAuthor());
        existing.setIsbn(newBook.getIsbn());
        existing.setAvailable(newBook.isAvailable());

        return repository.save(existing);
    }

    // 9. Mise à jour partielle (PATCH)
    public Book updateBookPartial(Long id, Book partialBook) {

        Book existing = repository.findById(id)
                .orElseThrow(() -> new BookNotFoundException("Livre introuvable : " + id));

        if (partialBook.getTitle() != null)
            existing.setTitle(partialBook.getTitle());

        if (partialBook.getAuthor() != null)
            existing.setAuthor(partialBook.getAuthor());

        if (partialBook.getIsbn() != null) {
            if (!existing.getIsbn().equals(partialBook.getIsbn())
                    && repository.existsByIsbn(partialBook.getIsbn())) {
                throw new DuplicateIsbnException("ISBN déjà existant : " + partialBook.getIsbn());
            }
            existing.setIsbn(partialBook.getIsbn());
        }

        if (partialBook.isAvailable() != existing.isAvailable()) {
            existing.setAvailable(partialBook.isAvailable());
        }

        return repository.save(existing);
    }
}
