package idao;

import models.Refugio;

public interface IRefugioDao {

    Refugio obtener();

    boolean modificar(Refugio refugio);
}