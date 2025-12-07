# coursework-d-25-t2-s-25-ap1-java_012

IMPORTANT STATEMENTS: 
pom.xml is changed.
# Added Build Plugins
- maven-compiler-plugin
- spring-boot-maven-plugin
- pluginManagement section (containing maven-site-plugin)
- Added reportSet to maven-javadoc-plugin

# Added Dependencies
- springdoc-openapi-starter-webmvc-ui
    To access swaggerui at http://localhost:2800/swagger-ui/index.html
- spring-boot-starter-web
- spring-boot-starter-test
- spring-boot-starter-data-jpa
- spring-boot-starter-data-rest
- spring-boot-devtools
- spring-boot-starter-security
- lombok
- spring-boot-starter-mail
    For emailing students
- h2
- jjwt-api
- jjwt-impl (runtime)
- jjwt-jackson (runtime)
- spring-security-test (test scope)
- poi-ooxml
- spring-boot-starter-validation

# To Run:
- Run backend in backend folder 'comp0010_coursework_group12' first using `mvn spring-boot:run` (it should run on the port 2800)  
- Run the command, `npm run dev`, in the frontend folder 'cw-frontend-javascript'
- Open your browser and access http://localhost:5173

# To Verify:
- In backend folder, execute `mvn compile test checkstyle:check spotbugs:check verify site` (as stated in the cw description).

# Features:
**Basically, you can...**
- Basic features include adding/deleting/editing/querying 
data of students, modules, registration and grades. 
- Computes and gives metadata like average grade on modules.

**Additionally, you can...** 
- Login as teachers/administrators to acquire different access...
- Batch process grades (on adding new grades) by uploading excel (template provided to download).
- REALLY send email to students in the students page for admin, notifying them about their grades and average grade.

**Access rights of login system...**
- admin can **access all features of this database system**.
- teachers can **change existing grades** on the module it teaches.
- students can **view their grades on a page with its metadata**.

# Notes before use
**ON LOGIN SYSTEM**:
- Default Password for admin is username: 'admin', password: '123456'.
- Teacher accounts are created with modules by admin, 
- with username as input and default password ("teach-" + modulecode)
- Student accounts are created with students by admin,
- with username as input and default password "password"

**Initial Demo Data**
- Again, since its very important, default admin has username 'admin' and password '123456'.
- Students with accounts with username 'Red','White','Black','Yellow' added initially.
- Modules with teacher accounts of 'MODU0001', 'MODU0002' added,
- username-password for teachers are 'teacher1'-'teach-MODU0001', 'teacher2'-'teach-MODU0002'.
- All existing Students are registered for all existing Modules.
- In admin's batch-grade-by-excel function, 
- the template excel can directly be used to add grades for those students on those modules.
 