package my.redis.pro;

import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.web.bind.annotation.*;

import java.util.List;

@RestController
@RequestMapping("/redis")
public class UserController {

    @Autowired
    private RedisUserService service;

    @PostMapping
    public String saveUser(@RequestBody User user){
        service.saveUser(user);
        return "User saved in Redis Successfully!";
    }
    @GetMapping("/{id}")
    public User getUser(@PathVariable String id){
        User user = service.getUser(id);
        return user;
    }

    @DeleteMapping("/{id}")
    public String deleteUser(@PathVariable String id){
         service.deleteUser(id);
        return "User delete from Redis Successfully!";
    }

    @GetMapping
    public List<User> getAllUsers(){
        return service.getAllUsers();
    }
}
