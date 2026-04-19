package com.project.common.validation;

import jakarta.validation.ConstraintValidator;
import jakarta.validation.ConstraintValidatorContext;

public class NipValidator implements ConstraintValidator<Nip, String> {
    @Override
    public boolean isValid(String raw, ConstraintValidatorContext c) {
        if (raw == null) return true;
        String nip = raw.replaceAll("\\D", "");
        if (nip.length() != 10) return false;
        int[] w = {6,5,7,2,3,4,5,6,7};
        int sum = 0;
        for (int i=0;i<9;i++) sum += (nip.charAt(i)-'0') * w[i];
        return sum % 11 == (nip.charAt(9)-'0');
    }
}
