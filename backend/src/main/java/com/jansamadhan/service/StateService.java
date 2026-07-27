package com.jansamadhan.service;

import com.jansamadhan.dto.request.StateRequestDTO;
import com.jansamadhan.dto.response.StateResponseDTO;

import java.util.List;

public interface StateService {
    StateResponseDTO createState(StateRequestDTO dto);
    StateResponseDTO getStateById(Long id);
    List<StateResponseDTO> getAllStates();
}
