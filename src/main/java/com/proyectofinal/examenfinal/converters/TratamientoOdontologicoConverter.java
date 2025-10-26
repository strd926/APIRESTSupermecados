package com.proyectofinal.examenfinal.converters;

import com.proyectofinal.examenfinal.models.TratamientoOdontologico;
import com.proyectofinal.examenfinal.repositories.TratamientoOdontologicoRepository;
import jakarta.enterprise.context.ApplicationScoped;
import jakarta.faces.component.UIComponent;
import jakarta.faces.context.FacesContext;
import jakarta.faces.convert.Converter;
import jakarta.faces.convert.FacesConverter;
import jakarta.inject.Inject;
import jakarta.inject.Named;

@Named
@ApplicationScoped
@FacesConverter(value = "tratamientoOdontologicoConverter", managed = true)
public class TratamientoOdontologicoConverter implements Converter<TratamientoOdontologico> {

    @Inject
    private TratamientoOdontologicoRepository tratamientoRepository;

    @Override
    public TratamientoOdontologico getAsObject(FacesContext context, UIComponent component, String value) {
        if (value == null || value.trim().isEmpty()) {
            return null;
        }
        
        try {
            Long id = Long.valueOf(value);
            return tratamientoRepository.find(id);
        } catch (NumberFormatException e) {
            return null;
        }
    }

    @Override
    public String getAsString(FacesContext context, UIComponent component, TratamientoOdontologico value) {
        if (value == null || value.getId() == null) {
            return "";
        }
        return value.getId().toString();
    }
}