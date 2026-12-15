package com.stackup.backend.service.user;

import java.util.List;

import org.springframework.data.domain.PageRequest;
import org.springframework.http.HttpStatus;
import org.springframework.stereotype.Service;

import com.stackup.backend.dto.api.ApiDataResponse;
import com.stackup.backend.exception.ApiException;
import com.stackup.backend.repository.CommentRepository;
import com.stackup.backend.repository.PostRepository;
import com.stackup.backend.repository.UserRepository;
import com.stackup.backend.service.comment.dto.ProfileCommentDTO;
import com.stackup.backend.service.post.dto.ProfilePostDTO;
import com.stackup.backend.service.user.dto.UserDTO;
import com.stackup.backend.service.user.dto.profile.ProfileMainInfo;
import com.stackup.backend.service.user.dto.profile.UserMainProfileDTO;

@Service 
public class UserService {
    private final UserRepository userRepository;
    private final PostRepository postRepository;
    private final CommentRepository commentRepository;

    public UserService(UserRepository userRepository, PostRepository postRepository, CommentRepository commentRepository){
        this.userRepository = userRepository;
        this.postRepository = postRepository;
        this.commentRepository = commentRepository;
    }

    public long calcReputation(long posts, long likes, long comentarios) {
        double media = (double) likes / Math.max(posts, 1);
        double confianca = Math.min(posts, 10) / 10.0;

        double score = 100 * Math.log1p(posts)
            + 50  * Math.log1p(likes)
            + 20  * Math.log1p(comentarios)
            + 30  * Math.log1p(media) * confianca;

        return Math.round(score);
    }

    public ApiDataResponse<UserMainProfileDTO> getProfileData(Long id){
        UserDTO user = UserDTO.from(userRepository
            .findById(id).orElseThrow(() ->  new ApiException(HttpStatus.NOT_FOUND, "user not found!")));


        List<ProfilePostDTO> topPosts = postRepository
            .findTopProfilePosts(id , PageRequest.of(0, 5));


        List<ProfileCommentDTO> topComments = commentRepository
            .findTopProfileComments(id, PageRequest.of(0, 5));


        ProfileMainInfo data = userRepository.findDataCount(id);
        long reputation = calcReputation(data.PostsCount(), data.PostsLikes() + data.CommentsLikes(), data.CommentsCount());

        return new ApiDataResponse<UserMainProfileDTO>(new UserMainProfileDTO(user, topPosts, topComments, data, reputation));
    }


}
