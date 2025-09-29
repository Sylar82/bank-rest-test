package com.example.bankcards.controller;

import com.example.bankcards.dto.CardDto;
import com.example.bankcards.dto.CreateCardRequest;
import com.example.bankcards.dto.TransferRequest;
import com.example.bankcards.exception.NotFoundException;
import com.example.bankcards.entity.User;
import com.example.bankcards.repository.UserRepository;
import com.example.bankcards.service.CardService;
import jakarta.validation.Valid;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.web.bind.annotation.*;

import java.security.Principal;

@RestController
@RequestMapping("/api/cards")
public class CardController {

    private final CardService cardService;
    private final UserRepository userRepository;

    public  CardController(CardService cardService, UserRepository userRepository) {
        this.cardService = cardService;
        this.userRepository = userRepository;
    }

    private Long currentUserId(Principal principal){
        String username = principal.getName();
        User user = userRepository.findByUsername(username)
                .orElseThrow(() -> new NotFoundException("User not found"));
        return (Long) user.getId();
    }

    @PreAuthorize("hasRole('ADMIN')")
    @PostMapping("/admin/users/{userId}")
    public ResponseEntity<CardDto> createForUser(@PathVariable Long userId, @Valid @RequestBody CreateCardRequest request){
        CardDto dto = cardService.createCardForUser(userId, request);
        return ResponseEntity.status(HttpStatus.CREATED).body(dto);
    }

    @PreAuthorize("hasRole('ADMIN')")
    @PatchMapping("/admin/{cardId}/block")
    public ResponseEntity<CardDto> blockAsAdmin(@PathVariable Long cardId){
         cardService.blockCardAsAdmin(cardId);
         return ResponseEntity.noContent().build();
    }

    @PreAuthorize("hasRole('ADMIN')")
    @PatchMapping("/admin/{cardId}/activate")
    public ResponseEntity<Void> activateCardForUser(@PathVariable Long cardId) {
        cardService.activateCardAsAdmin(cardId);
        return ResponseEntity.noContent().build();
    }

    @PreAuthorize("hasRole('USER')")
    @GetMapping("/me")
    public Page<CardDto> listMyCards(
            Principal principal,
            @RequestParam(required = false) String last4,
            Pageable pageable){
        Long uid = currentUserId(principal);
        return cardService.listUserCards(uid, last4, pageable);
    }

    @PreAuthorize("hasRole('USER')")
    @PostMapping("/{cardId}/block-request")
    public ResponseEntity<Void> requestBlockCard(@PathVariable Long cardId, Principal principal){
        Long uid = currentUserId(principal);
        cardService.requestBlock(uid, cardId);
        return ResponseEntity.accepted().build();
    }

    @PreAuthorize("hasRole('USER')")
    @PostMapping("/me/transfer")
    public ResponseEntity<Void> transfer(@Valid @RequestBody TransferRequest transferRequest, Principal principal){
        Long uid = currentUserId(principal);
        cardService.transferBetweenOwnCards(uid, transferRequest.getFromCardId(), transferRequest.getToCardId(), transferRequest.getAmount());
        return ResponseEntity.noContent().build();
    }

    @PreAuthorize("hasRole('USER')")
    @GetMapping("/{cardId}/balance")
    public ResponseEntity<CardDto> getBalance(
            @PathVariable Long cardId,
            Principal principal
    ) {
        Long uid = currentUserId(principal);
        CardDto dto = cardService.getBalance(uid, cardId);
        return ResponseEntity.ok(dto);
    }


}



