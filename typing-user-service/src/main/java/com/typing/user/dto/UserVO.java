package com.typing.user.dto;

import com.typing.user.entity.User;
import lombok.Data;

/**
 * 用户信息视图对象（不含密码）
 */
@Data
public class UserVO {

    private Long id;
    private String username;
    private String nickname;

    public static UserVO from(User user) {
        UserVO vo = new UserVO();
        vo.setId(user.getId());
        vo.setUsername(user.getUsername());
        vo.setNickname(user.getNickname());
        return vo;
    }
}
