package br.com.fatecmogidascruzes.bookstore.core.web;

import org.springframework.stereotype.Component;

import java.math.BigDecimal;
import java.text.NumberFormat;
import java.time.LocalDate;
import java.time.LocalDateTime;
import java.time.format.DateTimeFormatter;
import java.time.temporal.TemporalAccessor;
import java.util.Locale;

/**
 * Formatação padrão de valores exibidos nas telas.
 * Uso nos templates Thymeleaf: ${@fmt.brl(order.totalAmount)}, ${@fmt.cpf(customer.cpf)}, ${@fmt.data(order.createdAt)}.
 */
@Component("fmt")
public class ViewFormat {

    private static final Locale PT_BR = Locale.forLanguageTag("pt-BR");
    private static final DateTimeFormatter DATA = DateTimeFormatter.ofPattern("dd/MM/yyyy");
    private static final DateTimeFormatter DATA_HORA = DateTimeFormatter.ofPattern("dd/MM/yyyy HH:mm");

    /** 1234.5 -> "R$ 1.234,50" */
    public String brl(Number value) {
        BigDecimal amount = value == null ? BigDecimal.ZERO : new BigDecimal(value.toString());
        NumberFormat format = NumberFormat.getNumberInstance(PT_BR);
        format.setMinimumFractionDigits(2);
        format.setMaximumFractionDigits(2);
        return "R$ " + format.format(amount);
    }

    /** 12.5 -> "12,50" (medidas e pesos; a unidade fica no template) */
    public String decimal(Number value) {
        if (value == null) {
            return "";
        }
        NumberFormat format = NumberFormat.getNumberInstance(PT_BR);
        format.setMinimumFractionDigits(2);
        format.setMaximumFractionDigits(2);
        return format.format(new BigDecimal(value.toString()));
    }

    /** "12345678901" -> "123.456.789-01" (devolve o valor original se não tiver 11 dígitos) */
    public String cpf(String value) {
        String digits = onlyDigits(value);
        if (digits.length() != 11) {
            return value == null ? "" : value;
        }
        return digits.substring(0, 3) + "." + digits.substring(3, 6) + "." + digits.substring(6, 9) + "-" + digits.substring(9);
    }

    /** "01310100" -> "01310-100" (devolve o valor original se não tiver 8 dígitos) */
    public String cep(String value) {
        String digits = onlyDigits(value);
        if (digits.length() != 8) {
            return value == null ? "" : value;
        }
        return digits.substring(0, 5) + "-" + digits.substring(5);
    }

    /** ("11", "987654321") -> "(11) 98765-4321" */
    public String telefone(String ddd, String numero) {
        String digits = onlyDigits(numero);
        String formatted = digits.length() > 4
                ? digits.substring(0, digits.length() - 4) + "-" + digits.substring(digits.length() - 4)
                : digits;
        String dddDigits = onlyDigits(ddd);
        return dddDigits.isEmpty() ? formatted : "(" + dddDigits + ") " + formatted;
    }

    /** LocalDate ou LocalDateTime -> "dd/MM/yyyy" */
    public String data(TemporalAccessor value) {
        if (value instanceof LocalDate || value instanceof LocalDateTime) {
            return DATA.format(value);
        }
        return "";
    }

    /** LocalDateTime -> "dd/MM/yyyy HH:mm" */
    public String dataHora(LocalDateTime value) {
        return value == null ? "" : DATA_HORA.format(value);
    }

    private static String onlyDigits(String value) {
        return value == null ? "" : value.replaceAll("\\D", "");
    }
}
