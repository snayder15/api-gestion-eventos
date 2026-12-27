package com.gestion.eventos.api.service;

import com.gestion.eventos.api.domain.Speaker;
import com.gestion.eventos.api.dto.SpeakerRequestDto;
import com.gestion.eventos.api.exception.ResourceNotFoundException;
import com.gestion.eventos.api.mapper.SpeakerMapper;
import com.gestion.eventos.api.repository.SpeakerRepository;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.List;

@Service
@RequiredArgsConstructor
public class SpeakerService implements ISpeakerService{
    private final SpeakerRepository speakerRepository;
    private final SpeakerMapper speakerMapper;

    @Transactional(readOnly = true)
    @Override
    public List<Speaker> findAll() {
        return speakerRepository.findAll();
    }

    @Transactional(readOnly = true)
    @Override
    public Speaker findById(Long id) {
        return speakerRepository.findById(id).orElseThrow(() -> new ResourceNotFoundException("Ponente no encontado con ID: " + id));
    }
    @Transactional
    @Override
    public Speaker save(SpeakerRequestDto requestDto) {
        Speaker speaker = speakerMapper.toEntity(requestDto);
        return speakerRepository.save(speaker);
    }

    @Transactional
    @Override
    public Speaker update(Long id, SpeakerRequestDto requestDto) {
        Speaker existingSpeaker = speakerRepository.findById(id).orElseThrow(() -> new ResourceNotFoundException("Ponente no encontado con ID: " + id));
        speakerMapper.updateSpeakerFromDto(requestDto, existingSpeaker);
        return speakerRepository.save(existingSpeaker);
    }

    @Transactional
    @Override
    public void deleteById(Long id) {
        if(!speakerRepository.existsById(id)){
            throw new ResourceNotFoundException("Ponente no encontado con ID: " + id);
        }
        speakerRepository.deleteById(id);
    }
}
