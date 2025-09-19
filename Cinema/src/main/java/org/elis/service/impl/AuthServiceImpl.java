package org.elis.service.impl;

import java.util.Optional;
import org.elis.dto.*;
import org.elis.model.*;
import org.elis.repository.UtenteRepository;
import org.elis.service.AuthService;
import org.elis.security.JwtService;
import org.springframework.security.core.userdetails.UserDetails;
import org.springframework.security.core.userdetails.UserDetailsService;
import org.springframework.security.core.userdetails.UsernameNotFoundException;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.context.annotation.Lazy;
import org.springframework.security.authentication.AuthenticationManager;
import org.springframework.security.authentication.UsernamePasswordAuthenticationToken;

@Service
public class AuthServiceImpl implements AuthService, UserDetailsService
{
    private final UtenteRepository utenteRepository;
    private final PasswordEncoder passwordEncoder;
    private final JwtService jwtService;
    private final AuthenticationManager authenticationManager;

    public AuthServiceImpl(UtenteRepository utenteRepository, PasswordEncoder passwordEncoder, JwtService jwtService, @Lazy AuthenticationManager authenticationManager)
    {
        this.utenteRepository = utenteRepository;
        this.passwordEncoder = passwordEncoder;
        this.jwtService = jwtService;
        this.authenticationManager = authenticationManager;
    }

    @Override
    @Transactional
    public UtenteDTO registraCliente(RichiestaRegistrazioneDTO registrazioneDTO)
    {
        if (utenteRepository.existsByUsername(registrazioneDTO.getUsername()))
        {
            throw new RuntimeException("Username già in uso");
        }

        Utente nuovoUtente = new Utente();
        nuovoUtente.setNome(registrazioneDTO.getNome());
        nuovoUtente.setCognome(registrazioneDTO.getCognome());
        nuovoUtente.setUsername(registrazioneDTO.getUsername());
        nuovoUtente.setPassword(passwordEncoder.encode(registrazioneDTO.getPassword()));
        nuovoUtente.setRuolo(Ruolo.CLIENTE);
        nuovoUtente.setDataNascita(registrazioneDTO.getDataNascita());

        Utente utenteRegistrato = utenteRepository.save(nuovoUtente);

        UtenteDTO utenteDTO = new UtenteDTO();
        utenteDTO.setId(utenteRegistrato.getId());
        utenteDTO.setNome(utenteRegistrato.getNome());
        utenteDTO.setCognome(utenteRegistrato.getCognome());
        utenteDTO.setUsername(utenteRegistrato.getUsername());
        utenteDTO.setDataNascita(utenteRegistrato.getDataNascita());
        utenteDTO.setRuolo("CLIENTE");

        return utenteDTO;
    }

    @Override
    public AuthResponseDTO login(LoginRequestDTO loginDTO)
    {
        authenticationManager.authenticate(
                new UsernamePasswordAuthenticationToken(
                        loginDTO.getUsername(),
                        loginDTO.getPassword()
                )
        );

        Utente utente = utenteRepository.findByUsername(loginDTO.getUsername())
                .orElseThrow(() -> new UsernameNotFoundException("Utente non trovato"));

        String jwtToken = jwtService.generateToken(utente);

        AuthResponseDTO authResponseDTO = new AuthResponseDTO();
        authResponseDTO.setToken(jwtToken);
        authResponseDTO.setUsername(utente.getUsername());
        authResponseDTO.setRuolo(utente.getRuolo().name());
        return authResponseDTO;
    }

    @Override
    public UserDetails loadUserByUsername(String username) throws UsernameNotFoundException
    {
        Optional<Utente> utenteOptional = utenteRepository.findByUsername(username);
        if (utenteOptional.isEmpty())
        {
            throw new UsernameNotFoundException("Utente non trovato con username: " + username);
        }
        Utente utente = utenteOptional.get();

        return utente;
    }
}