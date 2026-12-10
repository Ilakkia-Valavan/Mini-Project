
package com.library.dao;

import java.sql.Connection;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;
import java.util.List;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertNotNull;
import static org.junit.jupiter.api.Assertions.assertNull;
import static org.junit.jupiter.api.Assertions.assertTrue;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;

import com.library.database.DatabaseConnection;
import com.library.model.Member;

class MemberDAOTest {

    private MemberDAO memberDAO;

    
    @BeforeEach
    void setUp() throws SQLException {

        memberDAO = new MemberDAO();

        // Delete borrowing records for our test members
        try (Connection connection = DatabaseConnection.getConnection();
            PreparedStatement statement = connection.prepareStatement(
                    "DELETE FROM borrowed_books WHERE member_id IN (?, ?)")) {

            statement.setString(1, "TEST-M001");
            statement.setString(2, "TEST-M002");

            statement.executeUpdate();
        }

        // Delete our test members
        try (Connection connection = DatabaseConnection.getConnection();
            PreparedStatement statement = connection.prepareStatement(
                    "DELETE FROM members WHERE member_id IN (?, ?)")) {

            statement.setString(1, "TEST-M001");
            statement.setString(2, "TEST-M002");

            statement.executeUpdate();
        }
    }


    @Test
    void testAddMember() throws SQLException {

        Member member = new Member(
                "John Smith",
                "TEST-M001",
                "john@example.com"
        );

        memberDAO.addMember(member);

        String sql = "SELECT * FROM members WHERE member_id = ?";

        try (Connection connection = DatabaseConnection.getConnection();
             PreparedStatement statement = connection.prepareStatement(sql)) {

            statement.setString(1, "TEST-M001");

            try (ResultSet resultSet = statement.executeQuery()) {

                assertTrue(resultSet.next());

                assertEquals("TEST-M001",
                        resultSet.getString("member_id"));

                assertEquals("John Smith",
                        resultSet.getString("name"));

                assertEquals("john@example.com",
                        resultSet.getString("email"));
            }
        }
    }


    @Test
    void testGetAllMembers() throws SQLException {

        Member member1 = new Member(
                "John Smith",
                "TEST-M001",
                "john@example.com"
        );

        Member member2 = new Member(
                "Sarah Lee",
                "TEST-M002",
                "sarah@example.com"
        );

        memberDAO.addMember(member1);
        memberDAO.addMember(member2);

        List<Member> members = memberDAO.getAllMembers();

        assertEquals(2, members.size());

        assertTrue(members.stream().anyMatch(member ->
                member.getMemberId().equals("TEST-M001")));

        assertTrue(members.stream().anyMatch(member ->
                member.getMemberId().equals("TEST-M002")));
    }


    @Test
    void testGetMemberByID() throws SQLException {

        Member member = new Member(
                "John Smith",
                "TEST-M001",
                "john@example.com"
        );

        memberDAO.addMember(member);

        Member retrievedMember =
                memberDAO.getMemberByID("TEST-M001");

        assertNotNull(retrievedMember);

        assertEquals("John Smith", retrievedMember.getName());
        assertEquals("TEST-M001", retrievedMember.getMemberId());
        assertEquals("john@example.com", retrievedMember.getEmail());
    }


    @Test
    void testGetMemberByIDWhenMemberDoesNotExist() throws SQLException {

        Member retrievedMember =
                memberDAO.getMemberByID("INVALID-ID");

        assertNull(retrievedMember);
    }


    @Test
    void testRemoveMember() throws SQLException {

        Member member = new Member(
                "John Smith",
                "TEST-M001",
                "john@example.com"
        );

        memberDAO.addMember(member);

        boolean result = memberDAO.removeMember("TEST-M001");

        assertTrue(result);

        Member retrievedMember =
                memberDAO.getMemberByID("TEST-M001");

        assertNull(retrievedMember);
    }


    @Test
    void testRemoveMemberWhenMemberDoesNotExist() throws SQLException {

        boolean result = memberDAO.removeMember("INVALID-ID");

        assertFalse(result);
    }





}
