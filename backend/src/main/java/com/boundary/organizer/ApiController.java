package com.boundary.organizer;

import jakarta.validation.Valid;
import jakarta.validation.constraints.NotBlank;
import org.springframework.http.HttpStatus;
import org.springframework.web.bind.annotation.*;
import org.springframework.web.server.ResponseStatusException;
import java.time.LocalDate;
import java.util.*;
import java.util.concurrent.atomic.AtomicLong;

@RestController
@RequestMapping("/api")
@CrossOrigin(origins = "*")
public class ApiController {
    private final Map<Long, Match> matches = new LinkedHashMap<>();
    private final AtomicLong ids = new AtomicLong(10);
    public ApiController() {
        matches.put(1L, new Match(1,"Ravens","Falcons","League match",LocalDate.now().plusDays(1),"16:30","North Ground","upcoming","T20"));
        matches.put(2L, new Match(2,"Strikers","Warriors","Semi-final",LocalDate.now().plusDays(3),"14:00","Central Oval","upcoming","T20"));
        matches.put(3L, new Match(3,"Ravens","Titans","Opening fixture",LocalDate.now().minusDays(2),"16:00","North Ground","completed","T20"));
    }
    @GetMapping("/health") public Map<String,String> health() { return Map.of("status","ok","service","Boundary Cricket Organizer"); }
    @PostMapping("/auth/login") public Map<String,Object> login(@Valid @RequestBody LoginRequest request) {
        String role = switch (request.username().toLowerCase(Locale.ROOT)) {
            case "admin" -> request.password().equals("admin123") ? "ADMIN" : null;
            case "student" -> request.password().equals("student123") ? "STUDENT" : null;
            default -> null;
        };
        if (role == null) throw new ResponseStatusException(HttpStatus.UNAUTHORIZED,"Incorrect username or password");
        return Map.of("username",request.username(),"role",role,"token",UUID.randomUUID().toString());
    }
    @GetMapping("/matches") public synchronized List<Match> allMatches() { return new ArrayList<>(matches.values()); }
    @PostMapping("/matches") @ResponseStatus(HttpStatus.CREATED) public synchronized Match create(@Valid @RequestBody MatchRequest r) {
        Match m = new Match(ids.incrementAndGet(),r.homeTeam(),r.awayTeam(),r.title(),r.date(),r.time(),r.venue(),"upcoming",r.format()); matches.put(m.id(),m); return m;
    }
    @PutMapping("/matches/{id}") public synchronized Match update(@PathVariable long id,@Valid @RequestBody MatchRequest r) {
        if (!matches.containsKey(id)) throw new ResponseStatusException(HttpStatus.NOT_FOUND,"Match not found");
        Match m = new Match(id,r.homeTeam(),r.awayTeam(),r.title(),r.date(),r.time(),r.venue(),"upcoming",r.format()); matches.put(id,m); return m;
    }
    @DeleteMapping("/matches/{id}") @ResponseStatus(HttpStatus.NO_CONTENT) public synchronized void delete(@PathVariable long id) {
        if (matches.remove(id) == null) throw new ResponseStatusException(HttpStatus.NOT_FOUND,"Match not found");
    }
    public record LoginRequest(@NotBlank String username,@NotBlank String password) {}
    public record MatchRequest(@NotBlank String homeTeam,@NotBlank String awayTeam,@NotBlank String title,LocalDate date,@NotBlank String time,@NotBlank String venue,@NotBlank String format) {}
    public record Match(long id,String homeTeam,String awayTeam,String title,LocalDate date,String time,String venue,String status,String format) {}
}
