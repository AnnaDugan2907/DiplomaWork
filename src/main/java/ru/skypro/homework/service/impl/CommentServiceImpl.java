package ru.skypro.homework.service.impl;

import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;
import ru.skypro.homework.dto.CommentDto;
import ru.skypro.homework.dto.Comments;
import ru.skypro.homework.dto.CreateOrUpdateComment;
import ru.skypro.homework.model.Ad;
import ru.skypro.homework.model.Comment;
import ru.skypro.homework.model.User;
import ru.skypro.homework.repository.AdRepository;
import ru.skypro.homework.repository.CommentRepository;
import ru.skypro.homework.repository.UserRepository;
import ru.skypro.homework.service.CommentService;

import java.time.Instant;
import java.util.List;
import java.util.stream.Collectors;

@Service
@RequiredArgsConstructor
public class CommentServiceImpl implements CommentService {
    private final CommentRepository commentRepository;
    private final AdRepository adRepository;
    private final UserRepository userRepository;

    @Override
    public Comments getComments(Integer adId) {
        List<CommentDto> list = commentRepository.findAllByAdId(adId).stream()
                .map(this::toDto).collect(Collectors.toList());
        Comments result = new Comments();
        result.setCount(list.size());
        result.setResults(list);
        return result;
    }

    @Override
    public CommentDto addComment(Integer adId, CreateOrUpdateComment body, String username) {
        Ad ad = adRepository.findById(adId)
                .orElseThrow(() -> new RuntimeException("Объявление не найдено"));
        User user = userRepository.findByUsername(username)
                .orElseThrow(() -> new RuntimeException("Пользователь не найден"));
        Comment comment = new Comment();
        comment.setText(body.getText());
        comment.setCreatedAt(Instant.now());
        comment.setAuthorFirstName(user.getFirstName());
        comment.setAuthorImage(user.getImage());
        comment.setUser(user);
        comment.setAd(ad);
        return toDto(commentRepository.save(comment));
    }

    @Override
    public void deleteComment(Integer adId, Integer commentId) {
        Comment comment = commentRepository.findById(commentId)
                .orElseThrow(() -> new RuntimeException("Комментарий не найден"));
        commentRepository.delete(comment);
    }

    @Override
    public CommentDto updateComment(Integer adId, Integer commentId, CreateOrUpdateComment body) {
        Comment comment = commentRepository.findById(commentId)
                .orElseThrow(() -> new RuntimeException("Комментарий не найден"));
        comment.setText(body.getText());
        return toDto(commentRepository.save(comment));
    }

    private CommentDto toDto(Comment comment) {
        CommentDto dto = new CommentDto();
        dto.setId(comment.getId());
        dto.setText(comment.getText());
        dto.setAuthorFirstName(comment.getAuthorFirstName());
        dto.setAuthorImage(comment.getAuthorImage());
        dto.setCreatedAt(comment.getCreatedAt() != null ? comment.getCreatedAt().toEpochMilli() : null);
        if (comment.getUser() != null) {
            dto.setAuthor(comment.getUser().getId());
        }
        return dto;
    }
}