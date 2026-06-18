package org.yaswanth.calorie_tracker_backend.service;

import lombok.NonNull;
import lombok.RequiredArgsConstructor;
import org.springframework.ai.chat.model.ChatResponse;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.http.HttpStatus;
import org.springframework.scheduling.annotation.Scheduled;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.web.multipart.MultipartFile;
import org.yaswanth.calorie_tracker_backend.config.R2Configuration;
import org.yaswanth.calorie_tracker_backend.dtos.*;
import org.yaswanth.calorie_tracker_backend.entity.CalorieLogs;
import org.yaswanth.calorie_tracker_backend.entity.DietPlan;
import org.yaswanth.calorie_tracker_backend.entity.DietPlanMeal;
import org.yaswanth.calorie_tracker_backend.entity.User;
import org.yaswanth.calorie_tracker_backend.exception.*;
import org.yaswanth.calorie_tracker_backend.repository.CalorieLogsRepository;
import org.yaswanth.calorie_tracker_backend.repository.DietPlanMealRepository;
import org.yaswanth.calorie_tracker_backend.repository.DietPlanRepository;
import org.yaswanth.calorie_tracker_backend.repository.UserRepository;
import org.yaswanth.calorie_tracker_backend.utils.FoodClassifier;
import org.yaswanth.calorie_tracker_backend.utils.JwtService;
import org.yaswanth.calorie_tracker_backend.utils.LabelResult;
import tools.jackson.databind.ObjectMapper;

import java.time.LocalDate;
import java.time.LocalDateTime;
import java.util.*;
import java.util.stream.Collectors;

@Service
@RequiredArgsConstructor
public class UserService {
    private final UserRepository userRepository;
    private final DietPlanRepository dietPlanRepository;
    private final DietPlanMealRepository dietPlanMealRepository;
    private final JwtService jwtService;
    private final CalorieLogsRepository calorieLogsRepository;
    private final R2Configuration r2Configuration;
    private final AiChatService AiChatService;
    private final FoodDetectionService imageRecognitionService;

    @Value("${presigned-url}")
    private String preSignedUrl;

    public UserDto getUser(String token) {
        User user = getExistingUser(token);
        return new UserDto(user.getId(), user.getEmail(),user.getDailyCaloriesLimit());
    }

    public CalorieLogResponseDto calorieResults(String token) {
        User user = getExistingUser(token);
        List<CalorieLogs> list =  calorieLogsRepository.findAllByUserId(user.getId());
        return new CalorieLogResponseDto(list);
    }

    public MealAddResponseDto addMealService(MultipartFile file, MealAddDto dto, String token) throws Exception {
        User user = getExistingUser(token);
            String key = UUID.randomUUID() + "_" + file.getOriginalFilename();
            List<LabelResult> results = imageRecognitionService.detectLabels(file);
            FoodClassifier.FoodAnalysisResult result = FoodClassifier.analyzeLabels(results, 0.75);
            if(!result.isFood){
                throw new InvalidFoodItem("Invalid food item");
            }
            r2Configuration.cloudflareR2Client().putObject(
                    "calorietracker",
                    key,
                    file
            );
            Map<String, ChatResponse> chatResponse = AiChatService.getResponse(key,dto.getQuantity());
            String json = chatResponse
                    .getOrDefault("generation",null)
                    .getResult()
                    .getOutput()
                    .getText();

            ObjectMapper mapper = new ObjectMapper();
            FoodAnalysis analysis =
                    mapper.readValue(json, FoodAnalysis.class);
            CalorieLogs log = buildCalorieLog(user.getId(),preSignedUrl + key,dto,analysis);
            calorieLogsRepository.save(log);
            return new MealAddResponseDto(
                    user.getEmail(),
                    dto.getDescription(),
                    preSignedUrl + key,
                    dto.getQuantity(),
                    analysis.getEstimated_calories(),
                    LocalDateTime.now(),
                    mapper.convertValue(analysis, Map.class),
                    "Meal added successfully"
            );
    }

    private @NonNull User getExistingUser(String token) {
        if (token == null) {
            throw new InvalidTokenException("Token not found");
        }
        token = token.replace("Bearer ", "");
        if (!jwtService.isValid(token)) {
            throw new InvalidTokenException("Token is invalid");
        }
        String email = jwtService.extractEmail(token);

        User user = userRepository.findByEmail(email);
        if (user == null) {
            throw new UserNotFoundException("User not found");
        }
        return user;
    }

    public CalorieLogs buildCalorieLog(Long id,String imageUrl,MealAddDto dto,FoodAnalysis analysis){
        CalorieLogs log = new CalorieLogs();

        log.setUserId(id);
        log.setName(dto.getName());
        log.setDescription(dto.getDescription());
        log.setImageUrl(imageUrl);
        log.setUserInputQuantity(dto.getQuantity());
        log.setLlmFoodAnalysis(analysis);
        return log;
    }
    
    public CalorieLogs searchCalorieLogById(String token,Long id){
        getExistingUser(token);

        Optional<CalorieLogs> log = calorieLogsRepository.findById(id);
        if(log.isEmpty()){
            throw new MealResultNotFound("Meal Result not found");
        }
        return log.get();
    }

    public List<CalorieSummaryDto> getCaloriesSummary(Long userId){
        return calorieLogsRepository.getDailyCalorieSummary(userId);
    }

    @Transactional(readOnly = true)
    public List<DietPlanDto> getActivePlanForUser(Long userId) {
        // 1. Fetch the active plan from DB
        List<DietPlan> dietPlan = dietPlanRepository.findActivePlanWithMealsByUserId(userId);
        if(dietPlan.isEmpty()) {
            throw new DietPlanNotFoundException("No active diet plan found for this user.");
        }

        // 2. Map individual meal entities to MealDTOs
        List<DietPlanMeal> mealEntities = dietPlan.stream().flatMap(plan -> plan.getMeals().stream()).toList();

        // 3. Group meals by Day of Week into a Map
        Map<String, List<MealDto>> groupedMeals = mealEntities.stream()
                .map(meal -> new MealDto(
                        meal.getId(),
                        meal.getMealType().name(), // e.g., "Breakfast"
                        meal.getTargetCalories(),
                        meal.getTargetProteinG(),
                        meal.getTargetCarbsG(),
                        meal.getTargetFatsG(),
                        meal.getSuggestedFoods()
                ))
                .collect(Collectors.groupingBy(
                        mealDto -> mealEntities.stream()
                                .filter(m -> m.getId().equals(mealDto.getMealId()))
                                .findFirst()
                                .get()
                                .getDayOfWeek()
                                .name() // e.g., "Monday"
                ));

        // 4. Calculate total plan daily calories safely
        int dailyTotalCalories = mealEntities.stream()
                .mapToInt(DietPlanMeal::getTargetCalories)
                .sum() / 7; // Average daily distribution, or read it directly from your User threshold

        return dietPlan.stream()
                .map(this::mapToDietPlanDto)
                .toList();
    }

    @Transactional
    public DietPlansDto createNewDietPlan(String token, createDietPlanRequestDto dto) {

        check_diet_exceptions(dto);

        // 1. Fetch user proxy or entity reference
        User user = getExistingUser(token);

        Long userId = user.getId();

        // 2. Business Logic: Deactivate old plans so only ONE is active at a time
        List<DietPlan> plan = dietPlanRepository.findActivePlanWithMealsByUserId(userId);

        // 3. Map DTO to DietPlan Root Entity
        DietPlan newPlan = new DietPlan();
        newPlan.setUser(user);
        newPlan.setPlanName(dto.getPlanName());
        newPlan.setDescription(dto.getDescription());
        newPlan.setStartDate(dto.getStartDate());
        newPlan.setEndDate(dto.getEndDate());
        newPlan.setActive(true);

        // 4. Map Child DTOs to DietPlanMeal Entities and link them to the root plan
        List<DietPlanMeal> mealEntities = dto.getMeals().stream().map(mealDto -> {
            DietPlanMeal meal = new DietPlanMeal();
            meal.setDietPlan(newPlan); // Establish parent-child relationship
            meal.setDayOfWeek(mealDto.getDayOfWeek());
            meal.setMealType(mealDto.getMealType());
            meal.setTargetCalories(mealDto.getTargetCalories());
            meal.setTargetProteinG(mealDto.getTargetProteinG());
            meal.setTargetCarbsG(mealDto.getTargetCarbsG());
            meal.setTargetFatsG(mealDto.getTargetFatsG());
            meal.setSuggestedFoods(mealDto.getSuggestedFoods());
            return meal;
        }).collect(Collectors.toList());

        // Attach meals list back to the root entity
        newPlan.setMeals(mealEntities);

        // 5. Save the plan. CascadeType.ALL will automatically save all the meals into diet_plan_meals!
        dietPlanRepository.save(newPlan);
        return new DietPlansDto(newPlan.getId(), newPlan.getPlanName(), "Plan created successfully");
    }

    @Transactional
    public DietPlansDto updateDietPlan(
            String token,
            createDietPlanRequestDto dto,
            Long planId
    ) {
        check_diet_exceptions(dto);

        User user = getExistingUser(token);

        DietPlan plan = dietPlanRepository.findById(planId)
                .orElseThrow(() -> new DietPlanNotFoundException("Diet plan not found"));

        if (!plan.getUser().getId().equals(user.getId())) {
            throw new InvalidUserException("Invalid User: You can only update your own diet plan.");
        }

        // Update parent fields
        plan.setPlanName(dto.getPlanName());
        plan.setDescription(dto.getDescription());
        plan.setStartDate(dto.getStartDate());
        plan.setEndDate(dto.getEndDate());

        // Remove old meals
        plan.getMeals().clear();

        // Create new meals
        List<DietPlanMeal> updatedMeals = dto.getMeals()
                .stream()
                .map(mealDto -> {
                    DietPlanMeal meal = new DietPlanMeal();

                    meal.setDietPlan(plan);
                    meal.setDayOfWeek(mealDto.getDayOfWeek());
                    meal.setMealType(mealDto.getMealType());

                    meal.setTargetCalories(mealDto.getTargetCalories());
                    meal.setTargetProteinG(mealDto.getTargetProteinG());
                    meal.setTargetCarbsG(mealDto.getTargetCarbsG());
                    meal.setTargetFatsG(mealDto.getTargetFatsG());

                    meal.setSuggestedFoods(mealDto.getSuggestedFoods());

                    return meal;
                })
                .toList();

        plan.getMeals().addAll(updatedMeals);

        dietPlanRepository.save(plan);
        return new DietPlansDto(plan.getId(), plan.getPlanName(), "Plan updated successfully");
    }

    private static void check_diet_exceptions(createDietPlanRequestDto dto) {
        for(createMealRequestDto check : dto.getMeals()){
            if(check.getDayOfWeek() == null){
                throw new InvalidInput("Invalid input. Please enter a valid day of the week.");
            }
            if(check.getMealType() == null){
                throw new InvalidInput("Invalid input. Please enter a valid meal type.");
            }
            if(check.getSuggestedFoods() == null){
                throw new InvalidInput("Invalid input. Please enter suggested foods.");
            }
            if(check.getTargetCarbsG() <= 0 || check.getTargetCalories() <= 0 ||
                    check.getTargetFatsG() <= 0 || check.getTargetProteinG() <= 0){
                throw new InvalidInput("Invalid input. Please enter valid values for carbs, calories, fats, and protein.");
            }
        }
    }

    private DietPlanDto mapToDietPlanDto(DietPlan plan) {
        List<DietPlanMeal> mealEntities = plan.getMeals();

        Map<String, List<MealDto>> groupedMeals = mealEntities.stream()
                .collect(Collectors.groupingBy(
                        meal -> meal.getDayOfWeek().name(),
                        Collectors.mapping(
                                meal -> new MealDto(
                                        meal.getId(),
                                        meal.getMealType().name(),
                                        meal.getTargetCalories(),
                                        meal.getTargetProteinG(),
                                        meal.getTargetCarbsG(),
                                        meal.getTargetFatsG(),
                                        meal.getSuggestedFoods()
                                ),
                                Collectors.toList()
                        )
                ));

        int dailyTotalCalories = mealEntities.stream()
                .mapToInt(DietPlanMeal::getTargetCalories)
                .sum();

        return new DietPlanDto(
                plan.getId(),
                plan.getPlanName(),
                plan.getDescription(),
                plan.getStartDate(),
                plan.getEndDate(),
                dailyTotalCalories,
                groupedMeals
        );
    }

    public DeleteResponseDto deleteDietPlan(String token, long planId) {
        User user = getExistingUser(token);

        // 1. Check existence and throw exception if not found
        if (!dietPlanRepository.existsByIdAndUserId(planId, user.getId())) {
            throw new DietPlanNotFoundException("Diet plan not found with ID: " + planId + " for this user.");
        }
        // 2. Perform the deletion
        dietPlanRepository.deleteById(planId);

        return new DeleteResponseDto("Diet plan deleted successfully", HttpStatus.NO_CONTENT.value());
    }

    public DeleteResponseDto updateTargetCalorie(String token,int targetCalorie) {
        User user = getExistingUser(token);
        user.setDailyCaloriesLimit(targetCalorie);
        userRepository.save(user);
        return new DeleteResponseDto("Target Calorie updated successfully", HttpStatus.NO_CONTENT.value());
    }

    @Scheduled(cron = "0 0 0 * * *") // every day at midnight
    @Transactional
    public void deleteExpiredDietPlans() {
        dietPlanRepository.deleteByEndDateBefore(LocalDate.now());
    }

}
