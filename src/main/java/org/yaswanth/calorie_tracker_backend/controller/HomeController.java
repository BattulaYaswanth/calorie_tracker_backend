package org.yaswanth.calorie_tracker_backend.controller;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import org.springframework.http.MediaType;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;
import org.springframework.web.multipart.MultipartFile;
import org.yaswanth.calorie_tracker_backend.dtos.*;
import org.yaswanth.calorie_tracker_backend.entity.CalorieLogs;
import org.yaswanth.calorie_tracker_backend.exception.InvalidTokenException;
import org.yaswanth.calorie_tracker_backend.service.UserService;
import org.yaswanth.calorie_tracker_backend.utils.JwtService;

import java.util.List;

@RestController
@RequestMapping("/home")
@RequiredArgsConstructor
public class HomeController {
    private final UserService userService;

    @GetMapping("/user")
    public UserDto userProfile(
            @RequestHeader("Authorization") String token
    ) {
        return userService.getUser(token);
    }

    @PostMapping("/update-targetcalorie")
    public DeleteResponseDto updateTargetCalorie(
            @RequestHeader("Authorization") String token,
            @RequestBody int targetCalorie
    ){
        return userService.updateTargetCalorie(token,targetCalorie);
    }

    @GetMapping("/calorie-results")
    public CalorieLogResponseDto previousCalorieResults(
            @RequestHeader("Authorization") String token
    ){
        return userService.calorieResults(token);
    }

    @GetMapping("/{id}")
    public CalorieLogs calorieResultsById(
            @RequestHeader("Authorization") String token,
            @PathVariable Long id
    ){
        return userService.searchCalorieLogById(token,id);
    }

    @PostMapping(
            value = "/add-meal",
            consumes = MediaType.MULTIPART_FORM_DATA_VALUE
    )
    public MealAddResponseDto addMeal(
            @ModelAttribute MealAddDto dto,
            @RequestHeader("Authorization") String token
    ) throws Exception {
        return userService.addMealService(dto.getFile(), dto, token);
    }

    @GetMapping("/calorie-summary")
    public List<CalorieSummaryDto> getCaloriesSummary(
            @RequestHeader("Authorization") String token
    ){
        return userService.getCaloriesSummary(userService.getUser(token).getId());
    }

    @GetMapping("/diet-plan")
    public List<DietPlanDto> getActiveDietPlan(
            @RequestHeader("Authorization") String token
    ) {
        return userService.getActivePlanForUser(userService.getUser(token).getId());
    }

    @PostMapping("/create-diet-plan")
    public DietPlansDto createDietPlan(
            @Valid @RequestBody createDietPlanRequestDto requestDTO,
            @RequestHeader("Authorization") String token) { // Or pass userId dynamically

        return userService.createNewDietPlan(token, requestDTO);
    }

    @PostMapping("/update-diet-plan/{planId}")
    public DietPlansDto updateDietPlan(
            @Valid @RequestBody createDietPlanRequestDto requestDTO,
            @RequestHeader("Authorization") String token,
            @PathVariable Long planId) { // Or pass userId dynamically

        return userService.updateDietPlan(token, requestDTO,planId);
    }

    @DeleteMapping("/delete-plan/{planId}")
    public DeleteResponseDto deleteDietPlan(
            @RequestHeader("Authorization") String token
            ,@PathVariable Long planId
    ){
        return userService.deleteDietPlan(token,planId);
    }

}
