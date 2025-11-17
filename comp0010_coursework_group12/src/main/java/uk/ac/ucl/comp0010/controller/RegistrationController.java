package uk.ac.ucl.comp0010.controller;

import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import uk.ac.ucl.comp0010.service.RegistrationService; // 按你的路径改

@RestController
@RequestMapping("/registrations") // 对应前端的 `${API_ENDPOINT}/registrations`
public class RegistrationController {

  private final RegistrationService registrationService;

  // 推荐构造器注入
  public RegistrationController(RegistrationService registrationService) {
    this.registrationService = registrationService;
  }

  /**
   * 调用 RegistrationService.addRegistration(String userName, String moduleCode)
   * 前端：POST /registrations?userName=xxx&moduleCode=yyy
   */
  @PostMapping
  public ResponseEntity<Void> addRegistration(
      @RequestParam String userName,
      @RequestParam String moduleCode) {

    registrationService.addRegistration(userName, moduleCode);
    // 创建成功，返回 201 即可，不需要返回 body
    return ResponseEntity.status(HttpStatus.CREATED).build();
  }

  /**
   * 下面这些是扩展接口示例（你以后可以用得到）
   */

  // 取消注册
  @DeleteMapping
  public ResponseEntity<Void> deleteRegistration(
      @RequestParam String userName,
      @RequestParam String moduleCode) {

    registrationService.deleteRegistration(userName, moduleCode);
    return ResponseEntity.noContent().build();
  }



}
