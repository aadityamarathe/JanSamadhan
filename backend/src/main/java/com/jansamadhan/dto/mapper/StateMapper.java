package com.jansamadhan.dto.mapper;

import com.jansamadhan.dto.request.StateRequestDTO;
import com.jansamadhan.dto.response.StateResponseDTO;
import com.jansamadhan.entity.State;
import org.springframework.stereotype.Component;

@Component
public class StateMapper {
    public StateResponseDTO toStateResponseDTO(State state) {
        if (state == null) {
            return null;
        }
        return StateResponseDTO.builder()
                .id(state.getId())
                .name(state.getName())
                .code(state.getCode())
                .build();
    }
    
    public State toState(StateRequestDTO dto) {
        if (dto == null) {
            return null;
        }
        State state = new State();
        state.setName(dto.getName());
        state.setCode(dto.getCode());
        return state;
    }
}
