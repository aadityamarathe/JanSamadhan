package com.jansamadhan.service.impl;

import com.jansamadhan.dto.mapper.StateMapper;
import com.jansamadhan.dto.request.StateRequestDTO;
import com.jansamadhan.dto.response.StateResponseDTO;
import com.jansamadhan.entity.State;
import com.jansamadhan.repository.StateRepository;
import com.jansamadhan.service.StateService;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.List;
import java.util.stream.Collectors;

@Service
@Slf4j
@RequiredArgsConstructor
public class StateServiceImpl implements StateService {

    private final StateRepository stateRepository;
    private final StateMapper stateMapper;

    @Override
    @Transactional
    public StateResponseDTO createState(StateRequestDTO dto) {
        State state = stateMapper.toState(dto);
        return stateMapper.toStateResponseDTO(stateRepository.save(state));
    }

    @Override
    @Transactional(readOnly = true)
    public StateResponseDTO getStateById(Long id) {
        return stateRepository.findById(id)
                .map(stateMapper::toStateResponseDTO)
                .orElseThrow(() -> new RuntimeException("State not found"));
    }

    @Override
    @Transactional(readOnly = true)
    public List<StateResponseDTO> getAllStates() {
        return stateRepository.findAll().stream()
                .map(stateMapper::toStateResponseDTO)
                .collect(Collectors.toList());
    }
}
