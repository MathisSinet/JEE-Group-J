package fr.cytech.jeegroupj.service;

import fr.cytech.jeegroupj.dao.ClaimCommentDAO;
import fr.cytech.jeegroupj.model.ClaimComment;

import java.util.List;

public class ClaimCommentService {
    public static List<ClaimComment> getByClaimId(Long claimId) {
        return new ClaimCommentDAO().findByClaimId(claimId);
    }

    public static void create(String content, long claimId, long authorId) {
        new ClaimCommentDAO().create(content.trim(), claimId, authorId);
    }
}
