package org.elis.config;

import org.elis.dto.ClienteDTO;
import org.elis.dto.TesseraFedeltaDTO;
import org.elis.model.Cliente;
import org.elis.model.TesseraFedelta;
import org.modelmapper.ModelMapper;
import org.modelmapper.PropertyMap;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;

@Configuration
public class ModelMapperConfig 
{
    @Bean
    ModelMapper modelMapper() 
    {
        ModelMapper mapper = new ModelMapper();

        mapper.addMappings(new PropertyMap<TesseraFedeltaDTO, TesseraFedelta>() 
        {
            @Override
            protected void configure() 
            {
                map(source.getPunti()).setPuntiAttuali(0);
                map(source.getDataEmissione()).setDataEmissione(null);
                skip(destination.getCliente());
            }
        });

        mapper.addMappings(new PropertyMap<TesseraFedelta, TesseraFedeltaDTO>() 
        {
            @Override
            protected void configure() 
            {
                map(source.getPuntiAttuali()).setPunti(0);
                map(source.getDataEmissione()).setDataEmissione(null);
            }
        });

        mapper.addMappings(new PropertyMap<Cliente, ClienteDTO>() 
        {
            @Override
            protected void configure() 
            {
            	
            }
        });

        mapper.addMappings(new PropertyMap<ClienteDTO, Cliente>() 
        {
            @Override
            protected void configure() 
            {
                skip(destination.getTesseraFedelta());
            }
        });

        return mapper;
    }
}