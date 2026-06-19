package com.scorp.core.eds.cf;

import com.scorp.core.eds.template.EDSTemplate;

import org.osgi.service.component.annotations.Component;

@Component(service = TemplateCFService.class)
public class TemplateCFServiceImpl
        implements TemplateCFService {

    @Override
    public void createTemplateCF(
            EDSTemplate template) {

        throw new RuntimeException(
                "TemplateCFService Invoked");
    }
}