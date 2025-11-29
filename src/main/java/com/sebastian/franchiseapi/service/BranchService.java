package com.sebastian.franchiseapi.service;

import com.sebastian.franchiseapi.model.Branch;
import com.sebastian.franchiseapi.repository.BranchRepository;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;
import reactor.core.publisher.Mono;

@Service
@RequiredArgsConstructor
public class BranchService {

    private final BranchRepository branchRepository;

    public Mono<Branch> createBranch(Branch branch) {
        return branchRepository.save(branch);
    }

    public Mono<Branch> updateBranchName(String branchId, String newName) {
        return branchRepository.findById(branchId)
                .flatMap(branch -> {
                    branch.setName(newName);
                    return branchRepository.save(branch);
                });
    }
}
