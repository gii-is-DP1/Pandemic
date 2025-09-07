package es.us.dp1.l3_04_24_25.pandemic.services.statistic;

import java.util.List;
import java.util.Optional;

import es.us.dp1.l3_04_24_25.pandemic.exceptions.ResourceNotFoundException;
import es.us.dp1.l3_04_24_25.pandemic.model.statistic.Achievement;
import es.us.dp1.l3_04_24_25.pandemic.repositories.statistic.AchievementRepository;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import jakarta.validation.Valid;

@Service
public class AchievementService {

    AchievementRepository achievementRepository;

    @Autowired
    public AchievementService(AchievementRepository achievementRepository){
        this.achievementRepository = achievementRepository;
    }

    @Transactional(readOnly = true)
    public List<Achievement> getAchievements(){
        return achievementRepository.findAll();
    }

    @Transactional(readOnly = true)
    public Achievement getById(int id){
        Optional<Achievement> result=achievementRepository.findById(id);
        return result.orElseThrow(() -> new ResourceNotFoundException("Achievement with id "+id+" not found"));
    }

    @Transactional
    public Achievement saveAchievement(@Valid Achievement newAchievement) {
        return achievementRepository.save(newAchievement);
    }


    @Transactional
    public void deleteAchievementById(int id){
        achievementRepository.deleteById(id);
    }

    @Transactional(readOnly = true)
    public Optional<Achievement> getAchievementByName(String name){
        return achievementRepository.findByName(name);
    }


}
