package com.cse.sms.security;

import com.cse.sms.config.CorsConfig;
import com.cse.sms.config.SecurityConfig;
import com.cse.sms.controller.AnnouncementController;
import com.cse.sms.controller.AuthController;
import com.cse.sms.controller.FeeController;
import com.cse.sms.controller.ProfileController;
import com.cse.sms.controller.ResultController;
import com.cse.sms.controller.StudentController;
import com.cse.sms.controller.TeacherController;
import com.cse.sms.controller.UserController;
import com.cse.sms.service.AnnouncementService;
import com.cse.sms.service.AuthService;
import com.cse.sms.service.FeeService;
import com.cse.sms.service.ProfileService;
import com.cse.sms.service.ReportCardPdfService;
import com.cse.sms.service.ResultService;
import com.cse.sms.service.StudentCsvService;
import com.cse.sms.service.StudentService;
import com.cse.sms.service.TeacherService;
import com.cse.sms.service.UserService;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.autoconfigure.web.servlet.WebMvcTest;
import org.springframework.boot.test.mock.mockito.MockBean;
import org.springframework.context.annotation.Import;
import org.springframework.http.MediaType;
import org.springframework.mock.web.MockMultipartFile;
import org.springframework.test.web.servlet.MockMvc;

import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.when;
import static org.springframework.security.test.web.servlet.request.SecurityMockMvcRequestPostProcessors.user;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.get;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.multipart;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.post;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.put;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.content;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.jsonPath;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;

/**
 * Checks the HTTP security rules with MockMvc.
 *
 * <p>Services are mocked here, so these tests check URL-level access only.
 * Record-level ownership remains covered by the service unit tests.</p>
 */
@WebMvcTest(controllers = {
        StudentController.class,
        TeacherController.class,
        UserController.class,
        AuthController.class,
        ProfileController.class,
        FeeController.class,
        AnnouncementController.class,
        ResultController.class
})
@Import({
        SecurityConfig.class,
        CorsConfig.class,
        RestAuthenticationEntryPoint.class,
        RestAccessDeniedHandler.class
})
class RoleUrlAccessIntegrationTest {

    @Autowired
    private MockMvc mockMvc;

    @MockBean
    private StudentService studentService;

    @MockBean
    private TeacherService teacherService;

    @MockBean
    private UserService userService;

    @MockBean
    private AuthService authService;

    @MockBean
    private ProfileService profileService;

    @MockBean
    private StudentCsvService studentCsvService;

    @MockBean
    private FeeService feeService;

    @MockBean
    private AnnouncementService announcementService;

    @MockBean
    private ResultService resultService;

    @MockBean
    private ReportCardPdfService reportCardPdfService;

    @MockBean
    private CustomUserDetailsService userDetailsService;

    @MockBean
    private JwtService jwtService;

    @Test
    void unauthenticatedRequestReturnsJson401() throws Exception {
        mockMvc.perform(get("/api/students"))
                .andExpect(status().isUnauthorized())
                .andExpect(content().contentTypeCompatibleWith(MediaType.APPLICATION_JSON))
                .andExpect(jsonPath("$.status").value(401))
                .andExpect(jsonPath("$.error").value("Unauthorized"));
    }

    @Test
    void studentCannotListStudents() throws Exception {
        mockMvc.perform(get("/api/students").with(user("student").roles("STUDENT")))
                .andExpect(status().isForbidden())
                .andExpect(jsonPath("$.status").value(403))
                .andExpect(jsonPath("$.error").value("Forbidden"));
    }

    @Test
    void studentCanOpenStudentDetailUrl() throws Exception {
        // The URL rule allows this so the service can check ownership of the id.
        mockMvc.perform(get("/api/students/7").with(user("student").roles("STUDENT")))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.success").value(true));
    }

    @Test
    void studentCannotListTeachers() throws Exception {
        mockMvc.perform(get("/api/teachers").with(user("student").roles("STUDENT")))
                .andExpect(status().isForbidden())
                .andExpect(jsonPath("$.status").value(403));
    }

    @Test
    void teacherCanListStudents() throws Exception {
        mockMvc.perform(get("/api/students").with(user("teacher").roles("TEACHER")))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.success").value(true));
    }

    @Test
    void teacherCannotListTeachers() throws Exception {
        mockMvc.perform(get("/api/teachers").with(user("teacher").roles("TEACHER")))
                .andExpect(status().isForbidden())
                .andExpect(jsonPath("$.status").value(403));
    }

    @Test
    void teacherCanOpenTeacherDetailUrl() throws Exception {
        // The URL rule allows this so the service can check owner matching.
        mockMvc.perform(get("/api/teachers/3").with(user("teacher").roles("TEACHER")))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.success").value(true));
    }

    @Test
    void adminCanListTeachers() throws Exception {
        mockMvc.perform(get("/api/teachers").with(user("admin").roles("ADMIN")))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.success").value(true));
    }

    @Test
    void studentCannotListAccounts() throws Exception {
        mockMvc.perform(get("/api/users").with(user("student").roles("STUDENT")))
                .andExpect(status().isForbidden())
                .andExpect(jsonPath("$.status").value(403));
    }

    @Test
    void teacherCannotCreateAccount() throws Exception {
        mockMvc.perform(post("/api/users")
                        .with(user("teacher").roles("TEACHER"))
                        .contentType(MediaType.APPLICATION_JSON)
                        .content("{\"email\":\"new@example.com\",\"password\":\"Student@123\",\"role\":\"ADMIN\"}"))
                .andExpect(status().isForbidden());
    }

    @Test
    void adminCanListAccounts() throws Exception {
        mockMvc.perform(get("/api/users").with(user("admin").roles("ADMIN")))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.success").value(true));
    }

    @Test
    void teacherCannotResetAccountPassword() throws Exception {
        mockMvc.perform(put("/api/users/3/password")
                        .with(user("teacher").roles("TEACHER"))
                        .contentType(MediaType.APPLICATION_JSON)
                        .content("{\"password\":\"Temp@123\"}"))
                .andExpect(status().isForbidden())
                .andExpect(jsonPath("$.status").value(403));
    }

    @Test
    void adminCanResetAccountPassword() throws Exception {
        mockMvc.perform(put("/api/users/3/password")
                        .with(user("admin").roles("ADMIN"))
                        .contentType(MediaType.APPLICATION_JSON)
                        .content("{\"password\":\"Temp@123\"}"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.success").value(true));
    }

    @Test
    void studentCanChangeOwnPassword() throws Exception {
        mockMvc.perform(post("/api/auth/change-password")
                        .with(user("student").roles("STUDENT"))
                        .contentType(MediaType.APPLICATION_JSON)
                        .content("{\"currentPassword\":\"Student@123\",\"newPassword\":\"New@12345\"}"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.success").value(true));
    }

    @Test
    void teacherCanUpdateOwnProfile() throws Exception {
        mockMvc.perform(put("/api/profile/me")
                        .with(user("teacher").roles("TEACHER"))
                        .contentType(MediaType.APPLICATION_JSON)
                        .content("{\"phone\":\"01800000000\",\"department\":\"CSE\"}"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.success").value(true));
    }

    @Test
    void studentCannotExportStudentsCsv() throws Exception {
        mockMvc.perform(get("/api/students/export").with(user("student").roles("STUDENT")))
                .andExpect(status().isForbidden());
    }

    @Test
    void teacherCanExportStudentsCsv() throws Exception {
        when(studentCsvService.exportStudents(any())).thenReturn("rollNumber\n");
        mockMvc.perform(get("/api/students/export").with(user("teacher").roles("TEACHER")))
                .andExpect(status().isOk());
    }

    @Test
    void teacherCannotImportStudentsCsv() throws Exception {
        mockMvc.perform(post("/api/students/import").with(user("teacher").roles("TEACHER")))
                .andExpect(status().isForbidden());
    }

    @Test
    void adminCanImportStudentsCsv() throws Exception {
        when(studentCsvService.importStudents(any(), any())).thenReturn(
                com.cse.sms.dto.CsvImportResult.builder().imported(0).skipped(0)
                        .errors(java.util.List.of()).build()
        );
        mockMvc.perform(multipart("/api/students/import")
                        .file(new MockMultipartFile(
                                "file", "students.csv", "text/csv", new byte[0]
                        ))
                        .with(user("admin").roles("ADMIN")))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.success").value(true));
    }

    @Test
    void teacherCannotReadFees() throws Exception {
        mockMvc.perform(get("/api/fees").with(user("teacher").roles("TEACHER")))
                .andExpect(status().isForbidden());
    }

    @Test
    void studentCanReadFees() throws Exception {
        mockMvc.perform(get("/api/fees").with(user("student").roles("STUDENT")))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.success").value(true));
    }

    @Test
    void studentCannotCreateFees() throws Exception {
        mockMvc.perform(post("/api/fees")
                        .with(user("student").roles("STUDENT"))
                        .contentType(MediaType.APPLICATION_JSON)
                        .content("{\"studentId\":1,\"feeType\":\"Tuition\",\"amount\":100,"
                                + "\"dueDate\":\"2026-12-31\",\"status\":\"PENDING\","
                                + "\"invoiceNumber\":\"INV-TEST-1\"}"))
                .andExpect(status().isForbidden());
    }

    @Test
    void adminCanCreateFees() throws Exception {
        mockMvc.perform(post("/api/fees")
                        .with(user("admin").roles("ADMIN"))
                        .contentType(MediaType.APPLICATION_JSON)
                        .content("{\"studentId\":1,\"feeType\":\"Tuition\",\"amount\":100,"
                                + "\"dueDate\":\"2026-12-31\",\"status\":\"PENDING\","
                                + "\"invoiceNumber\":\"INV-TEST-1\"}"))
                .andExpect(status().isCreated())
                .andExpect(jsonPath("$.success").value(true));
    }

    @Test
    void teacherCanReadAnnouncements() throws Exception {
        mockMvc.perform(get("/api/announcements").with(user("teacher").roles("TEACHER")))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.success").value(true));
    }

    @Test
    void teacherCannotCreateAnnouncements() throws Exception {
        mockMvc.perform(post("/api/announcements")
                        .with(user("teacher").roles("TEACHER"))
                        .contentType(MediaType.APPLICATION_JSON)
                        .content("{\"title\":\"Hello\",\"content\":\"Body\","
                                + "\"targetRole\":\"ALL\",\"status\":\"PUBLISHED\"}"))
                .andExpect(status().isForbidden());
    }

    @Test
    void adminCanCreateAnnouncements() throws Exception {
        mockMvc.perform(post("/api/announcements")
                        .with(user("admin").roles("ADMIN"))
                        .contentType(MediaType.APPLICATION_JSON)
                        .content("{\"title\":\"Hello\",\"content\":\"Body\","
                                + "\"targetRole\":\"ALL\",\"status\":\"PUBLISHED\"}"))
                .andExpect(status().isCreated())
                .andExpect(jsonPath("$.success").value(true));
    }

    @Test
    void teacherCanDownloadReportCardPdf() throws Exception {
        mockMvc.perform(get("/api/results/report-card/7/pdf").with(user("teacher").roles("TEACHER")))
                .andExpect(status().isOk());
    }
}
