# COMP0010 Group 12 Project Submission Report

## 1. Repository Information
**Git Repository:** [https://github.com/ucl-comp0010-2025-classroom/coursework-d-25-t2-s-25-ap1-java_012](https://github.com/ucl-comp0010-2025-classroom/coursework-d-25-t2-s-25-ap1-java_012)

**Project Structure:**
* **Backend Source Code:** `comp0010_coursework_group12/`
* **Frontend Source Code:** `cw-frontend-javascript/`

---

## 2. Group Members

| UCL ID | Name | Email | GitHub Username |
| :--- | :--- | :--- | :--- |
| **24025838** | Yuan (Daniel) Yao | zcabaoe@ucl.ac.uk | daniel-yaoyuan |
| **24017435** | Tianyi Zhao | zcabtz1@ucl.ac.uk | zty234 |
|**24012383** | Fangming (Kevin) Luan |zcabflu@ucl.ac.uk | Yoimiya42 |

---

## 3. General Contribution Score

| UCL ID | Contribution (%) |
| :--- | :--- |
| **24025838** | 120 |
| **24017435** | 120 |
| **24012383** | 120 |

---

## 4. Extension Summary

The following advanced features have been implemented to extend the core system functionality:

### 4.1 Login System & Role-Based Access Control (RBAC)
We implemented a secure login system supporting differentiated access rights for Administrators, Teachers, and Students:
* **Administrators:** Granted full access to all system features and database operations.
* **Teachers:** Authorized to modify existing grades specifically for the modules they teach.
* **Students:** Restricted to read-only access for viewing their own grades and associated modules.

> *Note: Further implementation details and procedures can be found in the `README.md` file located in the root directory.*

### 4.2 Batch Data Processing (Excel Integration)
To enhance administrative efficiency, we introduced a batch processing feature for grade entry:
* **Bulk Upload:** Supports adding multiple grade records by uploading an Excel file.
* **User Guidance:** Provides a downloadable, standardized Excel template on the interface to ensure data compatibility and reduce format errors. 

### 4.3 Automated Grade Analysis & Notification
We integrated an email service with the grade calculation logic:
* **Average Computation:** Automatically calculates the average grade for a selected student or a selected module.
* **Email Notification:** Sends a real-time email notification to the student containing their calculated average grade by Admin.


### 5. Issues to Note

##### 1. Continuous Integration (CI) Failed due to Objective Reasons
Due to objective reasons, our Continuous Integration (CI) workflow has consistently failed since `Continuous Integration (CI)[#220] , Dec 5, 1:28 AM GMT+9`. The reasons for failure are:
>The job was not started because recent account payments have failed or your spending limit needs to be increased. Please check the 'Billing & plans' section in your settings.

The last successful was `Continuous Integration (CI)[#219], Dec 5, 12:48 AM GMT+9`.


##### 2. Please Read `README.md` Before Running the Project

Please read `Installation & Setup` and `Quickstart and Credentials` sections in `README.md` before running the project.

After launching the frontend, you'll see a login page where you can log in using:
  - username: `admin`
  - password: `12345678`

as an administrator (ADMIN) role.

For more information and procedures on login system and role-based access control , please refer to the `README.md` file.