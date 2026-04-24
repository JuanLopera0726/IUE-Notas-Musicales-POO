package modelos;

public class NotaMusicalDTO {
    private TipoNota nota;
    private TipoFigura figura;
    private int octava;

    public NotaMusicalDTO() {
    }

    public NotaMusicalDTO(TipoNota nota, TipoFigura figura, int octava) {
        this.nota = nota;
        this.figura = figura;
        this.octava = octava;
    }

    public TipoNota getNota() {
        return nota;
    }

    public void setNota(TipoNota nota) {
        this.nota = nota;
    }

    public TipoFigura getFigura() {
        return figura;
    }

    public void setFigura(TipoFigura figura) {
        this.figura = figura;
    }

    public int getOctava() {
        return octava;
    }

    public void setOctava(int octava) {
        this.octava = octava;
    }

}
