package com.zeeyeh.quyvera.handler;

import org.apache.ibatis.type.BaseTypeHandler;
import org.apache.ibatis.type.JdbcType;

import java.sql.*;
import java.util.ArrayList;
import java.util.Arrays;
import java.util.List;

/**
 * @author Qinloren
 * @date 2026/12/30 19:52
 */
public class ListStringTypeHandler extends BaseTypeHandler<List<String>> {
    @Override
    public void setNonNullParameter(PreparedStatement ps, int i, List<String> parameter, JdbcType jdbcType) throws SQLException {
        Array array = ps.getConnection().createArrayOf("text", parameter.toArray(String[]::new));
        try {
            ps.setArray(i, array);
        } finally {
            array.free();;
        }
    }

    @Override
    public List<String> getNullableResult(ResultSet rs, String columnName) throws SQLException {
        return convert(rs.getArray(columnName));
    }

    @Override
    public List<String> getNullableResult(ResultSet rs, int columnIndex) throws SQLException {
        return convert(rs.getArray(columnIndex));
    }

    @Override
    public List<String> getNullableResult(CallableStatement cs, int columnIndex) throws SQLException {
        return convert(cs.getArray(columnIndex));
    }

    /**
     * 将数组转换为字符串列表
     * @param array 数组
     * @return 字符串列表
     */
    private List<String> convert(Array array) throws SQLException{
        if (array == null) {
            return null;
        }
        try {
            String[] values = (String[]) array.getArray();
            return new ArrayList<>(Arrays.asList(values));
        } finally {
            array.free();
        }
    }
}
