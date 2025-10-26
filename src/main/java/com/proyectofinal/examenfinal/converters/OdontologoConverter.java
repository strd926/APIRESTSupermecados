package com.proyectofinal.examenfinal.converters;

import com.proyectofinal.examenfinal.models.Odontologo;
import com.proyectofinal.examenfinal.repositories.OdontologoRepository;
import jakarta.enterprise.context.ApplicationScoped;
import jakarta.faces.component.UIComponent;
import jakarta.faces.context.FacesContext;
import jakarta.faces.convert.Converter;
import jakarta.faces.convert.FacesConverter;
import jakarta.inject.Inject;
import jakarta.inject.Named;

@Named
@ApplicationScoped
@FacesConverter(value = "odontologoConverter", managed = true)
public class OdontologoConverter implements Converter<Odontologo> {

    @Inject
    private OdontologoRepository odontologoRepository;

    @Override
    public Odontologo getAsObject(FacesContext context, UIComponent component, String value) {
        if (value == null || value.trim().isEmpty()) {
            return null;
        }
        
        try {
            Long id = Long.valueOf(value);
            return odontologoRepository.find(id);
        } catch (NumberFormatException e) {
            return null;
        }
    }

    @Override
    public String getAsString(FacesContext context, UIComponent component, Odontologo value) {
        if (value == null || value.getId() == null) {
            return "";
        }
        return value.getId().toString();
    }
}