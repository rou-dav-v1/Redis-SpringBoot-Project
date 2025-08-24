package my.redis.pro;

import com.fasterxml.jackson.databind.ObjectMapper;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.core.env.Environment;
import org.springframework.data.redis.core.RedisTemplate;
import org.springframework.data.redis.core.StringRedisTemplate;
import org.springframework.stereotype.Service;

import java.util.List;
import java.util.Set;
import java.util.concurrent.TimeUnit;
import java.util.stream.Collectors;

@Service
public class RedisUserService {

    @Autowired
    private RedisTemplate<String, Object> redisTemplate;

    @Autowired
    private ObjectMapper objectMapper;

    @Autowired
    Environment env;

    @Autowired
    StringRedisTemplate stringRedisTemplate;

    private static final String  KEY_PREFIX = "USER:";

    public void saveUser(User user){
        redisTemplate.opsForValue().set(KEY_PREFIX + user.getId(), user, Long.parseLong(env.getProperty("PERSIST_TIME","10")), TimeUnit.MINUTES);
    }

    public  User getUser(String id){
        Object userObject = redisTemplate.opsForValue().get(KEY_PREFIX+ id);
        if(userObject == null){
            return null;
        }
        return objectMapper.convertValue(userObject, User.class);
    }

    public void deleteUser(String id){
        redisTemplate.delete(KEY_PREFIX+id);
    }

    public List<User> getAllUsers(){
        Set<String> keys = stringRedisTemplate.keys(KEY_PREFIX + "*");
        if(keys==null || keys.isEmpty()){
            return List.of();
        }
        List<String> jsonData = stringRedisTemplate.opsForValue().multiGet(keys);
        if(jsonData==null){
            return List.of();
        }
        return jsonData.stream()
                .map(json->{
                    try{
                        return objectMapper.readValue(json, User.class);
                    }catch (Exception e){
                        e.printStackTrace();
                        return null;
                    }
                })
                .filter(usr->usr !=null)
                .collect(Collectors.toList());
    }
}
