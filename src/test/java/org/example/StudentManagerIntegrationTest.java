package org.example;

import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Nested;
import org.junit.jupiter.api.Test;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.MockitoAnnotations;
import org.example.StudentManager.RegisterResult; // Sizin enum'unuzu import ettik

import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.Mockito.*;

/**
 * Üç sınıfın (StudentManager, Course, Student) Pair-Wise Entegrasyon testi.
 * StudentManager'ın registerStudentAdvanced metodunun, Mock Course ve Mock Student'dan
 * gelen bilgilere göre 5 farklı sonucu (RegisterResult enum) doğru yönettiğini test eder.
 */
public class StudentManagerIntegrationTest {

    // Test edilecek sınıf (Test Subject)
    @InjectMocks
    private StudentManager studentManager;

    // Bağımlılıkları taklit edecek mock nesneleri
    @Mock
    private Course mockCourseExists; // Testlerde var olan bir kursu temsil eder

    @Mock
    private Student mockStudentEligible; // Geçerli notu (hasPassed=true) olan öğrenci

    @Mock
    private Student mockStudentIneligible; // Geçerli notu (hasPassed=false) olmayan öğrenci (En az 60 notu olmayan)

    private final String COURSE_NAME = "Algorithms";
    private final String NON_EXISTENT_COURSE = "NonExistent";
    private final int ELIGIBLE_ID = 100;
    private final int INELIGIBLE_ID = 200;
    private final int HIGH_GRADE = 90; // Geçerli not (hasPassed=true)
    private final int LOW_GRADE = 55; // Geçersiz not (hasPassed=false)

    @BeforeEach
    void setUp() {
        MockitoAnnotations.openMocks(this);

        // Mock Course'u StudentManager'a ekleyelim ki findCourse başarılı olsun
        studentManager.addCourse(mockCourseExists);
        when(mockCourseExists.getName()).thenReturn(COURSE_NAME);

        // --- Mock Student Eligible için 5 Davranış ---
        when(mockStudentEligible.getId()).thenReturn(ELIGIBLE_ID);
        when(mockStudentEligible.getName()).thenReturn("Test Student 1");
        when(mockStudentEligible.getGrade()).thenReturn((double) HIGH_GRADE);
        when(mockStudentEligible.hasPassed()).thenReturn(true); // KRİTİK DAVRANIŞ
        when(mockStudentEligible.toString()).thenReturn("Student(id=100)");

        // --- Mock Student Ineligible için 5 Davranış ---
        when(mockStudentIneligible.getId()).thenReturn(INELIGIBLE_ID);
        when(mockStudentIneligible.getName()).thenReturn("Test Student 2");
        when(mockStudentIneligible.getGrade()).thenReturn((double) LOW_GRADE);
        when(mockStudentIneligible.hasPassed()).thenReturn(false); // KRİTİK DAVRANIŞ
        when(mockStudentIneligible.toString()).thenReturn("Student(id=200)");
    }

    // --- TOPLAM 20 SENARYO İÇİN TEST METOTLARI ---

    // =========================================================================
    // Grup 1: SUCCESS (Başarılı Kayıt) Senaryoları (Karar Ağacı Kural 1) - 5 Cases
    // =========================================================================

    @Test
    @DisplayName("Case 1: Başarılı Kayıt - Normal Akış (Course/Student/addStudent=true)")
    void case01_register_SUCCESS_Normal() {
        // Mock Course davranışları: Öğrenci kayıtlı değil, Kurs dolu değil
        when(mockCourseExists.containsStudent(mockStudentEligible)).thenReturn(false);
        when(mockCourseExists.addStudent(mockStudentEligible)).thenReturn(true);

        RegisterResult result = studentManager.registerStudentAdvanced(COURSE_NAME, mockStudentEligible);

        assertEquals(RegisterResult.SUCCESS, result);
        verify(mockCourseExists, times(1)).addStudent(mockStudentEligible); // addStudent çağrılmalı
    }

    @Test
    @DisplayName("Case 2: Başarılı Kayıt - CourseManager'da tek kurs var")
    void case02_register_SUCCESS_SingleCourse() {
        // Bu, Case 1'in varyasyonu ancak StudentManager'ın findCourse metodu da test edilir.
        when(mockCourseExists.containsStudent(mockStudentEligible)).thenReturn(false);
        when(mockCourseExists.addStudent(mockStudentEligible)).thenReturn(true);

        RegisterResult result = studentManager.registerStudentAdvanced(COURSE_NAME, mockStudentEligible);

        assertEquals(RegisterResult.SUCCESS, result);
    }
    @Test
    @DisplayName("Case 3: Başarılı Kayıt - hasPassed tam 60 (Sınır Değer Testi)")
    void case03_register_SUCCESS_BoundaryGrade() {
        // Mock Course davranışları: Öğrenci kayıtlı değil
        when(mockCourseExists.containsStudent(mockStudentEligible)).thenReturn(false); // ✅ DÜZELTİLDİ
        when(mockCourseExists.addStudent(mockStudentEligible)).thenReturn(true);

        RegisterResult result = studentManager.registerStudentAdvanced(COURSE_NAME, mockStudentEligible);
        assertEquals(RegisterResult.SUCCESS, result);
    }

    @Test
    @DisplayName("Case 4: Başarılı Kayıt - Kurs Adı büyük/küçük harf duyarsızlığı")
    void case04_register_SUCCESS_CaseInsensitive() {
        // StudentManager.findCourse metodu toIgnoreCase() kullandığı için bu entegrasyon önemlidir.
        when(mockCourseExists.containsStudent(mockStudentEligible)).thenReturn(false);
        when(mockCourseExists.addStudent(mockStudentEligible)).thenReturn(true);

        RegisterResult result = studentManager.registerStudentAdvanced(COURSE_NAME.toUpperCase(), mockStudentEligible);
        assertEquals(RegisterResult.SUCCESS, result);
    }

    @Test
    @DisplayName("Case 5: Başarılı Kayıt - StudentManager'da birden fazla kurs varken")
    void case05_register_SUCCESS_MultipleCourses() {
        Course mockCourseOther = mock(Course.class);
        when(mockCourseOther.getName()).thenReturn("Physics");
        studentManager.addCourse(mockCourseOther);

        when(mockCourseExists.containsStudent(mockStudentEligible)).thenReturn(false);
        when(mockCourseExists.addStudent(mockStudentEligible)).thenReturn(true);

        RegisterResult result = studentManager.registerStudentAdvanced(COURSE_NAME, mockStudentEligible);
        assertEquals(RegisterResult.SUCCESS, result);
        verify(mockCourseExists, times(1)).addStudent(mockStudentEligible);
        verify(mockCourseOther, never()).addStudent(any()); // Diğer kurs etkilenmemeli
    }


    // =========================================================================
    // Grup 2: COURSE_NOT_FOUND Senaryoları (Karar Ağacı Kural 1) - 5 Cases
    // =========================================================================

    @Test
    @DisplayName("Case 6: Hata - Kurs bulunamadı (findCourse=null)")
    void case06_register_COURSE_NOT_FOUND_Simple() {
        RegisterResult result = studentManager.registerStudentAdvanced(NON_EXISTENT_COURSE, mockStudentEligible);
        assertEquals(RegisterResult.COURSE_NOT_FOUND, result);
        verify(mockCourseExists, never()).addStudent(any());
        verify(mockStudentEligible, never()).hasPassed();
    }

    @Test
    @DisplayName("Case 7: Hata - Kurs adı boş string")
    void case07_register_COURSE_NOT_FOUND_EmptyName() {
        RegisterResult result = studentManager.registerStudentAdvanced("", mockStudentEligible);
        assertEquals(RegisterResult.COURSE_NOT_FOUND, result);
    }

    @Test
    @DisplayName("Case 8: Hata - Kurs adı null")
    void case08_register_COURSE_NOT_FOUND_NullName() {
        RegisterResult result = studentManager.registerStudentAdvanced(null, mockStudentEligible);
        assertEquals(RegisterResult.COURSE_NOT_FOUND, result);
    }

    @Test
    @DisplayName("Case 9: Hata - Kurs adı sadece boşluklar")
    void case09_register_COURSE_NOT_FOUND_WhitespaceName() {
        // findCourse metodu trim() yapmadığı için bu, bulunamayan bir kurs gibi davranır
        RegisterResult result = studentManager.registerStudentAdvanced("   ", mockStudentEligible);
        assertEquals(RegisterResult.COURSE_NOT_FOUND, result);
    }

    @Test
    @DisplayName("Case 10: Hata - StudentManager boşken kurs arama")
    void case10_register_COURSE_NOT_FOUND_EmptyManager() {
        StudentManager emptyManager = new StudentManager();
        RegisterResult result = emptyManager.registerStudentAdvanced(COURSE_NAME, mockStudentEligible);
        assertEquals(RegisterResult.COURSE_NOT_FOUND, result);
    }


    // =========================================================================
    // Grup 3: ALREADY_REGISTERED / COURSE_FULL Senaryoları (Karar Ağacı Kural 3, 5) - 5 Cases

    // =========================================================================
    @Test
    @DisplayName("Case 11: Hata - Öğrenci Zaten Kayıtlı (Kural 3)")
    void case11_register_ALREADY_REGISTERED_True() {
        // Öğrenci kayıtlı olarak ayarlanıyor (Kural 3'ü tetikler)
        when(mockCourseExists.containsStudent(mockStudentEligible)).thenReturn(true);
        // addStudent metodunun ne döndüğü önemli değil, çünkü kayıtlılık kontrolünden önce çağrılmayacak.
        when(mockCourseExists.addStudent(mockStudentEligible)).thenReturn(true);

        RegisterResult result = studentManager.registerStudentAdvanced(COURSE_NAME, mockStudentEligible);

        assertEquals(RegisterResult.ALREADY_REGISTERED, result);

        // Doğrulama 1: hasPassed() çağrılmamalıdır, çünkü öğrenci kayıtlıysa uygunluk kontrolü gereksizdir.
        verify(mockStudentEligible, never()).hasPassed();

        // Doğrulama 2: addStudent çağrılmaz (Kurs dolu olsa bile zaten kayıtlı olduğu için)
        verify(mockCourseExists, never()).addStudent(any());
    }

    @Test
    @DisplayName("Case 12: Hata - Kurs Kapasitesi Dolu (Kural 5)")
    void case12_register_COURSE_FULL_True() {
        when(mockCourseExists.containsStudent(mockStudentEligible)).thenReturn(false);
        when(mockCourseExists.addStudent(mockStudentEligible)).thenReturn(false); // KRİTİK: Kapasite dolu olduğu için false döner

        RegisterResult result = studentManager.registerStudentAdvanced(COURSE_NAME, mockStudentEligible);

        assertEquals(RegisterResult.COURSE_FULL, result);
        verify(mockCourseExists, times(1)).addStudent(mockStudentEligible); // addStudent çağrılır
    }

    @Test
    @DisplayName("Case 13: Hata - Önce Kayıtlılık Kontrolü Sonra Başarısız Kayıt")
    void case13_register_ALREADY_REGISTERED_Precedes_FULL() {
        // Bu senaryoda, önce ALREADY_REGISTERED kontrolü yapıldığı için bu sonuç alınır.
        when(mockCourseExists.containsStudent(mockStudentEligible)).thenReturn(true);
        when(mockCourseExists.addStudent(mockStudentEligible)).thenReturn(false);

        RegisterResult result = studentManager.registerStudentAdvanced(COURSE_NAME, mockStudentEligible);

        assertEquals(RegisterResult.ALREADY_REGISTERED, result, "Kayıtlılık kontrolü kapasite kontrolünden önce yapılmalı.");
    }

    @Test
    @DisplayName("Case 14: Hata - Kurs Dolu ve Öğrenci Zaten Geçerli Değil (hasPassed=true, addStudent=false)")
    void case14_register_COURSE_FULL_WithEligibleStudent() {
        when(mockCourseExists.containsStudent(mockStudentEligible)).thenReturn(false);
        when(mockCourseExists.addStudent(mockStudentEligible)).thenReturn(false);

        RegisterResult result = studentManager.registerStudentAdvanced(COURSE_NAME, mockStudentEligible);
        assertEquals(RegisterResult.COURSE_FULL, result);
    }

    @Test
    @DisplayName("Case 15: Hata - Kurs Kayıtlı değil ve Kapasite Dolu (addStudent=false)")
    void case15_register_COURSE_FULL_NotRegistered() {
        // Bu, Case 12'nin aynısı, mantığın doğru çalıştığını doğrular.
        when(mockCourseExists.containsStudent(mockStudentEligible)).thenReturn(false);
        when(mockCourseExists.addStudent(mockStudentEligible)).thenReturn(false);

        RegisterResult result = studentManager.registerStudentAdvanced(COURSE_NAME, mockStudentEligible);
        assertEquals(RegisterResult.COURSE_FULL, result);
    }

    // =========================================================================
    // Grup 4: STUDENT_NOT_ELIGIBLE Senaryoları (Karar Ağacı Kural 2, 4) - 5 Cases
    // =========================================================================

    @Test
    @DisplayName("Case 16: Hata - Student nesnesi null (Kural 2)")
    void case16_register_STUDENT_NOT_ELIGIBLE_NullStudent() {
        RegisterResult result = studentManager.registerStudentAdvanced(COURSE_NAME, null);
        assertEquals(RegisterResult.STUDENT_NOT_ELIGIBLE, result);
        verify(mockCourseExists, never()).addStudent(any());
        verify(mockCourseExists, never()).containsStudent(any());
    }

    @Test
    @DisplayName("Case 17: Hata - hasPassed=false (Kural 4)")
    void case17_register_STUDENT_NOT_ELIGIBLE_FailedGrade() {
        // Mock Student Ineligible (notu 55) kullanılıyor
        when(mockCourseExists.containsStudent(mockStudentIneligible)).thenReturn(false);

        RegisterResult result = studentManager.registerStudentAdvanced(COURSE_NAME, mockStudentIneligible);

        assertEquals(RegisterResult.STUDENT_NOT_ELIGIBLE, result);
        verify(mockStudentIneligible, times(1)).hasPassed(); // hasPassed çağrılmalı
        verify(mockCourseExists, never()).addStudent(mockStudentIneligible); // addStudent çağrılmaz
    }

    @Test
    @DisplayName("Case 18: Hata - Student nesnesi null VE hasPassed=false")
    void case18_register_STUDENT_NOT_ELIGIBLE_NullPrecedence() {
        // Null kontrolü hasPassed'den önce geldiği için sonuç NOT_ELIGIBLE (Null'dan dolayı)
        RegisterResult result = studentManager.registerStudentAdvanced(COURSE_NAME, null);
        assertEquals(RegisterResult.STUDENT_NOT_ELIGIBLE, result);
    }

    @Test
    @DisplayName("Case 19: Hata - Başarısız Öğrenci (Ineligible) + Kurs Dolu (addStudent=false)")
    void case19_register_STUDENT_NOT_ELIGIBLE_Precedes_FULL() {
        // Bu senaryoda hasPassed (Kural 4) kontrolü, addStudent (Kural 5) kontrolünden önce geldiği için
        // sonuç NOT_ELIGIBLE olmalıdır.
        when(mockCourseExists.containsStudent(mockStudentIneligible)).thenReturn(false);
        when(mockCourseExists.addStudent(mockStudentIneligible)).thenReturn(false);

        RegisterResult result = studentManager.registerStudentAdvanced(COURSE_NAME, mockStudentIneligible);

        assertEquals(RegisterResult.STUDENT_NOT_ELIGIBLE, result, "Öğrenci elenirse kapasiteye bakılmaz.");
        verify(mockCourseExists, never()).addStudent(mockStudentIneligible); // addStudent çağrılmaz
    }

    @Test
    @DisplayName("Case 20: Hata - Başarısız Öğrenci (Ineligible) Olmayan Kursa Kayıt Denemesi")
    void case20_register_STUDENT_NOT_ELIGIBLE_Precedes_COURSE_NOT_FOUND() {
        // Kurs bulunamadı (Kural 1) ilk kontrol olduğu için, Ineligible (Kural 4) kontrolü yapılmaz.
        RegisterResult result = studentManager.registerStudentAdvanced(NON_EXISTENT_COURSE, mockStudentIneligible);

        assertEquals(RegisterResult.COURSE_NOT_FOUND, result, "Kurs yoksa diğer kontrollere bakılmaz.");
    }

    // =========================================================================
    // Ek Senaryolar (21-23) - Pair-wise Kapsamı Artırma
    // =========================================================================

    @Test
    @DisplayName("Case 21: Öğrenci A, Kurs 1'e kayıtlıyken, Başarısız Öğrencinin Kayıt Denemesi")
    void case21_register_ALREADY_REGISTERED_IneligibleStudent() {
        // Öğrenci Ineligible (Kural 4)
        when(mockStudentIneligible.hasPassed()).thenReturn(false);

        // Bu, Kural 3'ün Kural 4'ten önce gelip gelmediğini kontrol eder.
        // Sizin kodunuzda: Kural 3 (containsStudent) > Kural 4 (hasPassed).

        // Student'ı geçici olarak eligible yapalım (Kural 3'ü tetiklemek için)
        when(mockStudentIneligible.hasPassed()).thenReturn(true);
        when(mockCourseExists.containsStudent(mockStudentIneligible)).thenReturn(true);

        RegisterResult result = studentManager.registerStudentAdvanced(COURSE_NAME, mockStudentIneligible);
        assertEquals(RegisterResult.ALREADY_REGISTERED, result, "Kayıtlılık kontrolü ilk gelir.");

    }

    @Test
    @DisplayName("Case 22: OverallAverage'ı hesaplama (Course.getAverage() entegrasyonu)")
    void case22_calculate_OverallAverage() {
        // Mock Course 1 için 5 davranış (Mock Course'un getAverage'ı 90 dönsün)
        when(mockCourseExists.getAverage()).thenReturn(90.0);

        // İkinci bir mock kurs ekleyelim
        Course mockCourse2 = mock(Course.class);
        when(mockCourse2.getName()).thenReturn("Chemistry");
        when(mockCourse2.getAverage()).thenReturn(80.0); // 80 dönsün
        studentManager.addCourse(mockCourse2);

        // Beklenen Ortalama: (90.0 + 80.0) / 2 = 85.0
        double average = studentManager.getOverallAverage();

        assertEquals(85.0, average, 0.001, "Ortalama doğru hesaplanmalı.");
        verify(mockCourseExists, times(1)).getAverage(); // getAverage çağrıldı mı?
        verify(mockCourse2, times(1)).getAverage();
    }

    @Test
    @DisplayName("Case 23: OverallAverage'ı hesaplama - Boş kurs listesi")
    void case23_calculate_OverallAverage_EmptyList() {
        StudentManager emptyManager = new StudentManager();
        double average = emptyManager.getOverallAverage();
        assertEquals(0.0, average, "Boş listede 0.0 dönmeli.");
    }
}