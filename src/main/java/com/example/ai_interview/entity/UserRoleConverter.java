package com.example.ai_interview.entity;

import jakarta.persistence.AttributeConverter;
import jakarta.persistence.Converter;

/** UserRole 枚举与数据库字符串的转换器 */
@Converter(autoApply = true)
public class UserRoleConverter implements AttributeConverter<UserRole, String> {

    @Override
    public String convertToDatabaseColumn(UserRole attribute) {
        return attribute == null ? UserRole.USER.getValue() : attribute.getValue();
    }

    @Override
    public UserRole convertToEntityAttribute(String dbData) {
        return UserRole.from(dbData);
    }
}
