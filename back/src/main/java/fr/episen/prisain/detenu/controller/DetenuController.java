package fr.episen.prisain.detenu.controller;

import fr.episen.prisain.detenu.dto.CreerDetenuRequest;
import fr.episen.prisain.detenu.dto.DetenuResponse;
import fr.episen.prisain.detenu.service.DetenuService;
import fr.episen.prisain.detenu.service.NumeroEcrouDejaUtiliseException;
import jakarta.validation.Valid;
import org.springframework.http.HttpStatus;
import org.springframework.http.ProblemDetail;
import org.springframework.web.bind.annotation.ExceptionHandler;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.ResponseStatus;
import org.springframework.web.bind.annotation.RestController;

import java.util.List;

@RestController
@RequestMapping("/api/detenus")
public class DetenuController {

    private final DetenuService service;

    public DetenuController(DetenuService service) {
        this.service = service;
    }

    @GetMapping
    public List<DetenuResponse> lister() {
        return service.lister();
    }

    @PostMapping
    @ResponseStatus(HttpStatus.CREATED)
    public DetenuResponse creer(@Valid @RequestBody CreerDetenuRequest demande) {
        return service.creer(demande);
    }

    @ExceptionHandler(NumeroEcrouDejaUtiliseException.class)
    public ProblemDetail numeroEcrouDejaUtilise(NumeroEcrouDejaUtiliseException e) {
        return ProblemDetail.forStatusAndDetail(HttpStatus.CONFLICT, e.getMessage());
    }
}
