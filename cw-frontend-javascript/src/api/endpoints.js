export const API = {
  AUTH: {
    LOGIN: "/auth/login",
  },

  STUDENT: {
    GRADES: "/student/me/grades",
    AVERAGE_GRADE: "/student/me/average-grade", // ReportController
  },

  TEACHER: {
    MODULES: "/teacher/me/modules",
  },

  ADMIN: {
    REGISTRATIONS: "/admin/registrations",
    
    GRADES: "/admin/grades",

    EXCEL_TEMPLATE: "/admin/excel/template",
    EXCEL_UPLOAD: "/admin/excel/upload",

    REPORT_STUDENT_AVG: (id) => `/admin/report/students/${id}/average-grade`, // ReportController
    REPORT_MODULE_AVG: (code) => `/admin/report/modules/${code}/average-grade`, // ReportController
    EMAIL_STUDENT_AVG: (id) => `/admin/report/students/${id}/email-average-grade`, // ReportController
  }
}