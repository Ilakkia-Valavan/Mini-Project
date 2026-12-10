
package com.library.dao;

import java.sql.Connection;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;
import java.util.List;

import javax.sql.DataSource;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertNotNull;
import static org.junit.jupiter.api.Assertions.assertNull;
import static org.junit.jupiter.api.Assertions.assertTrue;

import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.context.SpringBootTest;

import com.library.model.Member;

@SpringBootTest
class MemberDAOTest {

    @Autowired
    private MemberDAO memberDAO;

    @Autowired
    private DataSource dataSource;

    private static final String TEST_MEMBER_1 = "TEST-M001";
    private static final String TEST_MEMBER_2 = "TEST-M002";

    @BeforeEach
    void setUp() throws SQLException {

        // Delete borrowing records for our test members
        String deleteBorrowedBooksSQL =
                "DELETE FROM borrowed_books WHERE member_id IN (?, ?)";

        try (Connection connection = dataSource.getConnection();
             PreparedStatement statement =
                     connection.prepareStatement(deleteBorrowedBooksSQL)) {

            statement.setString(1, TEST_MEMBER_1);
            statement.setString(2, TEST_MEMBER_2);

            statement.executeUpdate();
        }

        // Delete our test members
        String deleteMembersSQL =
                "DELETE FROM members WHERE member_id IN (?, ?)";

        try (Connection connection = dataSource.getConnection();
             PreparedStatement statement =
                     connection.prepareStatement(deleteMembersSQL)) {

            statement.setString(1, TEST_MEMBER_1);
            statement.setString(2, TEST_MEMBER_2);

            statement.executeUpdate();
        }
    }

    @Test
    void testAddMember() throws SQLException {

        Member member = new Member(
                "John Smith",
                TEST_MEMBER_1,
                "john@example.com"
        );

        memberDAO.addMember(member);

        String sql = "SELECT * FROM members WHERE member_id = ?";

        try (Connection connection = dataSource.getConnection();
             PreparedStatement statement = connection.prepareStatement(sql)) {

            statement.setString(1, TEST_MEMBER_1);

            try (ResultSet resultSet = statement.executeQuery()) {

                assertTrue(resultSet.next());

                assertEquals(
                        TEST_MEMBER_1,
                        resultSet.getString("member_id")
                );

                assertEquals(
                        "John Smith",
                        resultSet.getString("name")
                );

                assertEquals(
                        "john@example.com",
                        resultSet.getString("email")
                );
            }
        }
    }

    @Test
    void testGetAllMembers() throws SQLException {

        Member member1 = new Member(
                "John Smith",
                TEST_MEMBER_1,
                "john@example.com"
        );

        Member member2 = new Member(
                "Sarah Lee",
                TEST_MEMBER_2,
                "sarah@example.com"
        );

        memberDAO.addMember(member1);
        memberDAO.addMember(member2);

        List<Member> members = memberDAO.getAllMembers();

        assertEquals(2, members.size());

        assertTrue(members.stream().anyMatch(member ->
                member.getMemberId().equals(TEST_MEMBER_1)));

        assertTrue(members.stream().anyMatch(member ->
                member.getMemberId().equals(TEST_MEMBER_2)));
    }

    @Test
    void testGetMemberByID() throws SQLException {

        Member member = new Member(
                "John Smith",
                TEST_MEMBER_1,
                "john@example.com"
        );

        memberDAO.addMember(member);

        Member retrievedMember =
                memberDAO.getMemberByID(TEST_MEMBER_1);

        assertNotNull(retrievedMember);

        assertEquals("John Smith", retrievedMember.getName());
        assertEquals(TEST_MEMBER_1, retrievedMember.getMemberId());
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
                TEST_MEMBER_1,
                "john@example.com"
        );

        memberDAO.addMember(member);

        boolean result = memberDAO.removeMember(TEST_MEMBER_1);

        assertTrue(result);

        Member retrievedMember =
                memberDAO.getMemberByID(TEST_MEMBER_1);

        assertNull(retrievedMember);
    }

    @Test
    void testRemoveMemberWhenMemberDoesNotExist() throws SQLException {

        boolean result = memberDAO.removeMember("INVALID-ID");

        assertFalse(result);
    }
}
