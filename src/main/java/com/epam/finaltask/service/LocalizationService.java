package com.epam.finaltask.service;

import org.springframework.context.MessageSource;
import org.springframework.context.NoSuchMessageException;
import org.springframework.context.i18n.LocaleContextHolder;
import org.springframework.stereotype.Service;

@Service
public class LocalizationService {

    private final MessageSource messageSource;

    public LocalizationService(MessageSource messageSource) {
        this.messageSource = messageSource;
    }

    public String getMessage(String code, Object... args) {
        return messageSource.getMessage(code, args, LocaleContextHolder.getLocale());
    }

    public String resolveMessage(String codeOrMessage, Object... args) {
        if (codeOrMessage == null || codeOrMessage.isBlank()) {
            return getMessage("error.server.message");
        }
        try {
            return getMessage(codeOrMessage, args);
        } catch (NoSuchMessageException exception) {
            return codeOrMessage;
        }
    }
}
