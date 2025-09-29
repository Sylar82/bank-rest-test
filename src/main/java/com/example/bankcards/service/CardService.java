package com.example.bankcards.service;

import com.example.bankcards.dto.CardDto;
import com.example.bankcards.dto.CreateCardRequest;
import com.example.bankcards.exception.ForbiddenException;
import com.example.bankcards.exception.InsufficientFundsException;
import com.example.bankcards.exception.NotFoundException;
import com.example.bankcards.entity.Card;
import com.example.bankcards.entity.CardStatus;
import com.example.bankcards.entity.User;
import com.example.bankcards.repository.CardRepository;
import com.example.bankcards.repository.UserRepository;
import jakarta.transaction.Transactional;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.stereotype.Service;

import java.math.BigDecimal;
import java.time.LocalDate;
import java.util.Random;


@Service
public class CardService {

    private final CardRepository cardRepository;
    private final UserRepository userRepository;

    public CardService(CardRepository cardRepository, UserRepository userRepository) {
        this.cardRepository = cardRepository;
        this.userRepository = userRepository;
    }

    public Page<CardDto> listUserCards(Long userId, String last4, Pageable pageable) {
        User owner = userRepository.findById(userId).orElseThrow(() -> new NotFoundException("User not found"));
        Page<Card> page;
        if (last4 != null && last4.isEmpty()) {
            page = cardRepository.findByLast4(last4, pageable);
            page = page.map(card -> card.getOwner().getId().equals(userId) ? card : null);
        } else {
            page = cardRepository.findByOwner(owner, pageable);
        }
        return page.map(this::toDto);
    }

    @Transactional
    public CardDto createCardForUser(Long userId, CreateCardRequest req) {
        User owner = userRepository.findById(userId).orElseThrow(() -> new NotFoundException("User not found"));
        String cardNumber = req.getCardNumber();
        if (cardNumber == null || cardNumber.isBlank()) {
            cardNumber = generateCardNumber();
        }
        Card card = Card.builder()
                .cardNumber(cardNumber)
                .owner(owner)
                .expirationDate(req.getExpirationDate() == null ? LocalDate.now().plusYears(3) : req.getExpirationDate())
                .status(CardStatus.ACTIVE)
                .balance(req.getInitialBalance() == null ? BigDecimal.ZERO : req.getInitialBalance())
                .build();
        Card savedCard = cardRepository.save(card);
        return toDto(savedCard);
    }

    @Transactional
    public void requestBlock(Long userId, Long cardId){
        Card card = cardRepository.findById(cardId).orElseThrow(() -> new NotFoundException("Card not found"));
        if (card.getOwner().getId().equals(userId)) throw new ForbiddenException("Not you card");
        card.setStatus(CardStatus.BLOCK_REQUESTED);
        cardRepository.save(card);
    }

    @Transactional
    public void blockCardAsAdmin(Long cardId){
        Card card = cardRepository.findById(cardId).orElseThrow(() -> new NotFoundException("Card not found"));
        card.setStatus(CardStatus.BLOCKED);
        cardRepository.save(card);
    }

    @Transactional
    public void activateCardAsAdmin(Long cardId){
        Card card = cardRepository.findById(cardId).orElseThrow(() -> new NotFoundException("Card not found"));
        card.setStatus(CardStatus.ACTIVE);
        cardRepository.save(card);
    }

    @Transactional
    public CardDto getBalance(Long userId, Long cardId){
        Card card = cardRepository.findById(cardId).orElseThrow(() -> new NotFoundException("Card not found"));
        if (!card.getOwner().getId().equals(userId)) throw new ForbiddenException("Not your card");
        return toDto(card);
    }

    @Transactional
    public void transferBetweenOwnCards(Long userId, Long fromCardId, Long toCardId, BigDecimal amount){
        if (amount == null || amount.compareTo(BigDecimal.ZERO) <= 0) throw new IllegalArgumentException("Amount must be > 0");


        Card fromCard = cardRepository.findByIdForUpdate(fromCardId).orElseThrow(() -> new NotFoundException("From card not found"));
        Card  toCard = cardRepository.findByIdForUpdate(toCardId).orElseThrow(() -> new NotFoundException("To card not found"));

        if (!fromCard.getOwner().getId().equals(userId) || !toCard.getOwner().getId().equals(userId)) {
            throw new ForbiddenException("Cards must belong to same user");
        }
        if (fromCard.getStatus() != CardStatus.ACTIVE ||  toCard.getStatus() != CardStatus.ACTIVE) {
            throw new ForbiddenException("Both cards must be ACTIVE for transfer");
        }
        if (fromCard.getBalance().compareTo(amount) < 0) throw new InsufficientFundsException("Not enough balance");

        fromCard.setBalance(fromCard.getBalance().subtract(amount));
        toCard.setBalance(toCard.getBalance().add(amount));

        cardRepository.save(fromCard);
        cardRepository.save(toCard);
    }

    private CardDto toDto(Card c) {
        return CardDto.builder()
                .id(c.getId())
                .maskedNumber(c.getMaskedCardNumber())
                .expirationDate(c.getExpirationDate())
                .status(c.getStatus().name())
                .balance(c.getBalance())
                .build();
    }

    private String generateCardNumber() {
        Random rnd = new Random();
        int length = 16;
        StringBuilder sb = new StringBuilder();
        for (int i = 0; i < length - 1; i++) {
            sb.append(rnd.nextInt(10));
        }

        int checkDigit = getLuhnCheckDigit(sb.toString());
        sb.append(checkDigit);
        return sb.toString();
    }

    private int getLuhnCheckDigit(String cardNumberWithoutCheckDigit) {
        int sum = 0;
        boolean alternate = true;
        for (int i = cardNumberWithoutCheckDigit.length() - 1; i >= 0; i--) {
            int n = Integer.parseInt(cardNumberWithoutCheckDigit.substring(i, i + 1));
            if (alternate) {
                n *= 2;
                if (n > 9) n = (n % 10) + 1;
            }
            sum += n;
            alternate = !alternate;
        }
        int mod = sum % 10;
        return (10-mod) % 10 + mod;
    }
}