package com.pharmacy.mapper;

import com.baomidou.mybatisplus.core.mapper.BaseMapper;
import com.baomidou.mybatisplus.core.metadata.IPage;
import com.pharmacy.entity.SysUser;
import org.apache.ibatis.annotations.Param;
import org.apache.ibatis.annotations.Select;

public interface SysUserMapper extends BaseMapper<SysUser> {

    @Select("<script>" +
            "SELECT u.*, r.role_name, s.store_name " +
            "FROM sys_user u " +
            "LEFT JOIN sys_role r ON u.role_id = r.id " +
            "LEFT JOIN sys_store s ON u.store_id = s.id " +
            "WHERE u.deleted = 0 " +
            "<if test='kw != null and kw != \"\"'> AND (u.username LIKE CONCAT('%',#{kw},'%') OR u.real_name LIKE CONCAT('%',#{kw},'%') OR u.phone LIKE CONCAT('%',#{kw},'%')) </if>" +
            "<if test='roleId != null'> AND u.role_id = #{roleId} </if>" +
            "<if test='storeId != null'> AND u.store_id = #{storeId} </if>" +
            "ORDER BY u.id" +
            "</script>")
    IPage<SysUser> selectUserPage(IPage<SysUser> page,
                                  @Param("kw") String kw,
                                  @Param("roleId") Long roleId,
                                  @Param("storeId") Long storeId);
}
