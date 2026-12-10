
package com.library.dao;

import java.sql.Connection;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;
import java.util.ArrayList;
import java.util.List;

import javax.sql.DataSource;

import org.springframework.stereotype.Repository;

import com.library.model.Member;

@Repository
public class MemberDAO {

    private final DataSource dataSource;

    // Constructor injection
    public MemberDAO(DataSource dataSource) {
        this.dataSource = dataSource;
    }

    // Add a new member to the database
    public void addMember(Member member) throws SQLException {

        String sql = "INSERT INTO members (member_id, name, email) "
                + "VALUES (?, ?, ?)";

        try (Connection connection = dataSource.getConnection();
             PreparedStatement statement = connection.prepareStatement(sql)) {

            statement.setString(1, member.getMemberId());
            statement.setString(2, member.getName());
            statement.setString(3, member.getEmail());

            statement.executeUpdate();
        }
    }

    // Retrieve all members from the database
    public List<Member> getAllMembers() throws SQLException {

        List<Member> members = new ArrayList<>();

        String sql = "SELECT * FROM members";

        try (Connection connection = dataSource.getConnection();
             PreparedStatement statement = connection.prepareStatement(sql);
             ResultSet resultSet = statement.executeQuery()) {

            while (resultSet.next()) {

                Member member = new Member(
                        resultSet.getString("name"),
                        resultSet.getString("member_id"),
                        resultSet.getString("email")
                );

                members.add(member);
            }
        }

        return members;
    }

    // Retrieve one member using their member ID
    public Member getMemberByID(String memberId) throws SQLException {

        String sql = "SELECT * FROM members WHERE member_id = ?";

        try (Connection connection = dataSource.getConnection();
             PreparedStatement statement = connection.prepareStatement(sql)) {

            statement.setString(1, memberId);

            try (ResultSet resultSet = statement.executeQuery()) {

                if (resultSet.next()) {

                    Member member = new Member(
                            resultSet.getString("name"),
                            resultSet.getString("member_id"),
                            resultSet.getString("email")
                    );

                    return member;
                }
            }
        }

        return null;
    }

    // Remove a member from the database
    public boolean removeMember(String memberId) throws SQLException {

        String sql = "DELETE FROM members WHERE member_id = ?";

        try (Connection connection = dataSource.getConnection();
             PreparedStatement statement = connection.prepareStatement(sql)) {

            statement.setString(1, memberId);

            int rowsAffected = statement.executeUpdate();

            return rowsAffected > 0;
        }
    }
}
