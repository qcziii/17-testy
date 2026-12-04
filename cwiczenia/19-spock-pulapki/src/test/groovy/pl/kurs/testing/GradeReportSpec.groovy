package pl.kurs.testing

import spock.lang.Specification

class GradeReportSpec extends Specification {

    def grades = Mock(GradeRepository)
    def report = new GradeReport(grades)

    static final OLA = [
            new Grade('matematyka', 5), new Grade('matematyka', 4), new Grade('matematyka', 4),
            new Grade('polski', 6), new Grade('polski', 5),
            new Grade('fizyka', 5)]

    def "średnie z przedmiotów, zaokrąglone do 2 miejsc"() {
        given:
        grades.findByStudent('ola') >> OLA

        when:
        def result = report.averages('ola')

        then:
        [fizyka: 5.0, matematyka: 4.33, polski: 5.5].each { subject, avg ->
            result[subject] == avg
        }
    }

    def "przedmioty zagrożone: średnia poniżej 2.0"() {
        given:
        grades.findByStudent('jan') >> [new Grade('chemia', 1), new Grade('chemia', 2), new Grade('wf', 6), new Grade('biologia', 2)]

        expect:
        report.failingSubjects('jan') == ['chemia']
    }

    def "dobre oceny: promocja z wyróżnieniem"() {
        given:
        grades.findByStudent('ola') >> OLA

        when:
        def certificate = report.certificate('ola')

        then:
        hasDistinction(certificate)
    }

    def "świadectwo czyta oceny ucznia z repozytorium"() {
        given:
        grades.findByStudent('ola') >> OLA

        when:
        def certificate = report.certificate('ola')

        then:
        2 * grades.findByStudent('ola')
        certificate.startsWith('PROMOCJA')
    }

    def "zagrożony przedmiot: brak promocji"() {
        given:
        grades.findByStudent('jan') >> [new Grade('chemia', 1), new Grade('wf', 6)]

        when:
        def certificate = report.certificate('jan')

        then:
        certificate = 'BRAK PROMOCJI'
    }

    def "uczeń bez ocen: wyjątek"() {
        given:
        grades.findByStudent('nowy') >> []

        when:
        report.certificate('nowy')

        then:
        thrown(IllegalStateException)
    }

    void hasDistinction(String certificate) {
        certificate == 'PROMOCJA Z WYRÓŻNIENIEM'
    }
}
