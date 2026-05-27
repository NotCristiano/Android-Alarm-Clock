package pt.uevora.alarm

import org.junit.Test
import org.junit.Assert.assertEquals

class AlarmEntityTest {

    @Test
    fun alarmEntity_constructor_setsPropertiesCorrectly() {
        // testamos se as propriedades são definidas corretamente no construtor
        val expectedHour = 8
        val expectedMinute = 30
        val expectedLabel = "Trabalho"
        val expectedIsEnabled = true

        // criamos a situação acima
        val alarm = AlarmEntity(
            hour = expectedHour,
            minute = expectedMinute,
            label = expectedLabel,
            isEnabled = expectedIsEnabled
        )

        // garantir que correu bem
        assertEquals("A hora deve ser a mesma definida no construtor", expectedHour, alarm.hour)
        assertEquals("Os minutos devem ser os mesmos definidos no construtor", expectedMinute, alarm.minute)
        assertEquals("A label deve ser a mesma definida no construtor", expectedLabel, alarm.label)
        assertEquals("O estado isEnabled deve ser o mesmo definido no construtor", expectedIsEnabled, alarm.isEnabled)
    }

    @Test
    fun alarmEntity_defaultValues_areCorrect() {
        // aqui testamos se os valores padrão são aplicados corretamente
        val alarm = AlarmEntity(hour = 7, minute = 0)

        // garantir que correu bem
        assertEquals("A label padrão deve ser 'New Alarm'", "New Alarm", alarm.label)
        assertEquals("O estado padrão de isEnabled deve ser true", true, alarm.isEnabled)
        assertEquals("O tempo de snooze padrão deve ser 10", 10, alarm.timeSnooze)
    }
}
