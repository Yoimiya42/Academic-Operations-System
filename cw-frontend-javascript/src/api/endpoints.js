export const API = {
  AUTH: {
    LOGIN: "/auth/login", // AuthController - login
  },

  STUDENT: {
    GRADES: "/student/me/grades", // GradeController - getMyGrades
    AVERAGE_GRADE: "/student/me/average-grade", // ReportController - getMyAverageGrade
  },

  TEACHER: {
    MODULES: "/teacher/me/modules", // TeacherController - getMyModules
    MODULES_GRADES: (moduleCode) => `/teacher/me/modules/${moduleCode}/grades`, // TeacherController - getModuleGrades
    UPDATE_GRADE: (moduleCode, gradeId) => `/teacher/me/modules/${moduleCode}/grades/${gradeId}`, // TeacherController - updateGrade
  },

  ADMIN: {
    SDR_STUDENTS: "/sdr/students",   // Spring Data REST: StudentRepository
    SDR_MODULES: "/sdr/modules",     // Spring Data REST: ModuleRepository
   
    REGISTRATIONS: "/admin/registrations", // RegistrationController - addRegistration, deleteRegistration
    STUDENT_REGISTRATIONS: (username) => `/admin/registrations/student/${username}`, // RegistrationController
    MODULE_REGISTRATIONS: (moduleCode) => `/admin/registrations/module/${moduleCode}`, // RegistrationController

    GRADES: "/admin/grades", // GradeController - listGrades, addGrade
    GRADE: (gradeId) => `/admin/grades/${gradeId}`, // GradeController - readGrade, updateGrade, deleteGrade

    EXCEL_TEMPLATE: "/admin/excel/template",
    EXCEL_UPLOAD: "/admin/excel/upload",

    REPORT_STUDENT_AVG: (id) => `/admin/report/students/${id}/average-grade`, // ReportController
    REPORT_MODULE_AVG: (code) => `/admin/report/modules/${code}/average-grade`, // ReportController 
    EMAIL_STUDENT_AVG: (id) => `/admin/report/students/${id}/email-average-grade`, // ReportController
  }
}