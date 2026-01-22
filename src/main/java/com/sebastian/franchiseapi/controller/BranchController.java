package com.sebastian.franchiseapi.controller;

import com.sebastian.franchiseapi.model.Branch;
import com.sebastian.franchiseapi.service.BranchService;
import lombok.RequiredArgsConstructor;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;
import reactor.core.publisher.Mono;

@RestController
@RequiredArgsConstructor
@RequestMapping("/branches")
public class BranchController {

    private final BranchService branchService;


    @PostMapping
    public Mono<Branch> createBranch(@RequestBody Branch branch) {
        return branchService.createBranch(branch);
    }


    @PutMapping("/{id}/name")
    public Mono<ResponseEntity<Branch>> updateBranchName(
            @PathVariable String id,
            @RequestParam String name) {

        return branchService.updateBranchName(id, name)
                .map(ResponseEntity::ok)
                .onErrorResume(IllegalArgumentException.class,
                        e -> Mono.just(ResponseEntity.notFound().build()));
    }

}
