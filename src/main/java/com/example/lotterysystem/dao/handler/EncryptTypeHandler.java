package com.example.lotterysystem.dao.handler;

import cn.hutool.crypto.SecureUtil;
import cn.hutool.crypto.symmetric.AES;
import com.example.lotterysystem.dao.dataobject.Encrypt;
import org.apache.ibatis.type.BaseTypeHandler;
import org.apache.ibatis.type.JdbcType;
import org.apache.ibatis.type.MappedJdbcTypes;
import org.apache.ibatis.type.MappedTypes;
import org.springframework.util.StringUtils;

import java.nio.charset.StandardCharsets;
import java.sql.CallableStatement;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;

@MappedTypes(Encrypt.class)
@MappedJdbcTypes(JdbcType.VARCHAR)//转换后的jdbc类型
public class EncryptTypeHandler extends BaseTypeHandler<Encrypt> {
    //密钥
    private final byte[] KEYS = "123456789abcdefg".getBytes(StandardCharsets.UTF_8);

    /**
     * @param ps        SQL预编译的对象
     * @param i         需要赋值的索引位置
     * @param parameter 原本位置 i 需要赋的值
     * @param jdbcType  JDBC的类型
     * @throws SQLException
     */
    //设置/处理参数

    //通常在存储值的时候
    @Override
    public void setNonNullParameter(PreparedStatement ps, int i, Encrypt parameter, JdbcType jdbcType) throws SQLException {
        if (parameter == null || parameter.getValue() == null) {
            ps.setString(i, null);
            return;
        }
        System.out.println("加密的内容：" + parameter.getValue());
        //加密
        AES aes = SecureUtil.aes(KEYS);
        String str = aes.encryptHex(parameter.getValue());
        ps.setString(i, str);

    }

    /**
     * @param rs         查询到的结果集
     * @param columnName 索引名
     * @return
     * @throws SQLException
     */
    //获取值
    @Override
    public Encrypt getNullableResult(ResultSet rs, String columnName) throws SQLException {
        return decrypt(rs.getString(columnName));
    }

    //获取值
    @Override
    public Encrypt getNullableResult(ResultSet rs, int columnIndex) throws SQLException {
        return decrypt(rs.getString(columnIndex));
    }

    //获取值
    @Override
    public Encrypt getNullableResult(CallableStatement cs, int columnIndex) throws SQLException {
        return decrypt(cs.getString(columnIndex));
    }

    private Encrypt decrypt(String str) {
        if (!StringUtils.hasText(str)) {
            return null;
        }
        AES aes = SecureUtil.aes(KEYS);
        return new Encrypt(aes.decryptStr(str));//进行解密

    }
}
