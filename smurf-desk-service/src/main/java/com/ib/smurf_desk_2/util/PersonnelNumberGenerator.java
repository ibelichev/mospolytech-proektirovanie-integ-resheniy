package com.ib.smurf_desk_2.util;

import org.hibernate.HibernateException;
import org.hibernate.engine.spi.SharedSessionContractImplementor;
import org.hibernate.generator.BeforeExecutionGenerator;
import org.hibernate.generator.EventType;

import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;
import java.util.EnumSet;

public class PersonnelNumberGenerator implements BeforeExecutionGenerator {

    @Override
    public Object generate(SharedSessionContractImplementor session, Object owner, Object currentValue, EventType eventType) {
        try {
            var connectionAccess = session.getJdbcConnectionAccess();
            var connection = connectionAccess.obtainConnection();
            try (PreparedStatement ps = connection.prepareStatement("SELECT nextval('personnel_number_seq')");
                 ResultSet rs = ps.executeQuery()) {
                if (rs.next()) {
                    long nextVal = rs.getLong(1);
                    return String.format("%06d", nextVal);
                }
            } finally {
                connectionAccess.releaseConnection(connection);
            }
        } catch (SQLException e) {
            throw new HibernateException("Не удалось сгенерировать personnelNumber", e);
        }
        throw new HibernateException("Sequence personnel_number_seq не вернула значение");
    }

    @Override
    public EnumSet<EventType> getEventTypes() {
        return EnumSet.of(EventType.INSERT);
    }
}