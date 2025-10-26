package com.proyectofinal.examenfinal.converters;

import com.proyectofinal.examenfinal.models.EspecialidadOdontologica;
import com.proyectofinal.examenfinal.repositories.EspecialidadOdontologicaRepository;
import jakarta.enterprise.context.ApplicationScoped;
import jakarta.faces.component.UIComponent;
import jakarta.faces.context.FacesContext;
import jakarta.faces.convert.Converter;
import jakarta.faces.convert.FacesConverter;
import jakarta.inject.Inject;
import jakarta.inject.Named;

@Named
@ApplicationScoped
@FacesConverter(value = "especialidadOdontologicaConverter", managed = true)
public class EspecialidadOdontologicaConverter implements Converter<EspecialidadOdontologica> {

    @Inject
    private EspecialidadOdontologicaRepository especialidadRepository;

    @Override
    public EspecialidadOdontologica getAsObject(FacesContext context, UIComponent component, String value) {
        if (value == null || value.trim().isEmpty()) {
            return null;
        }
        
        try {
            Long id = Long.valueOf(value);
            return especialidadRepository.find(id);
        } catch (NumberFormatException e) {
            return null;
        }
    }

    @Override
    public String getAsString(FacesContext context, UIComponent component, EspecialidadOdontologica value) {
        if (value == null || value.getId() == null) {
            return "";
        }
        return value.getId().toString();
    }
}