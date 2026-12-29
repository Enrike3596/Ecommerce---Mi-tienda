package com.tienda.tienda_online.Entity;

import jakarta.persistence.Column;
import jakarta.persistence.Entity;
import jakarta.persistence.Id;
import jakarta.persistence.IdClass;
import jakarta.persistence.Table;
import java.io.Serializable;
import java.util.Objects;

@Entity
@Table(name = "usuario_roles")
@IdClass(Usuarios_Roles.UsuarioRolId.class)
public class Usuarios_Roles {

    @Id
    @Column(name = "usuario_id", nullable = false)
    private Long usuarioId;

    @Id
    @Column(name = "rol_id", nullable = false)
    private Long rolId;

    public Usuarios_Roles() {
    }

    public Usuarios_Roles(Long usuarioId, Long rolId) {
        this.usuarioId = usuarioId;
        this.rolId = rolId;
    }

    public Long getUsuarioId() {
        return usuarioId;
    }

    public void setUsuarioId(Long usuarioId) {
        this.usuarioId = usuarioId;
    }

    public Long getRolId() {
        return rolId;
    }

    public void setRolId(Long rolId) {
        this.rolId = rolId;
    }

    public static class UsuarioRolId implements Serializable {

        private static final long serialVersionUID = 1L;

        private Long usuarioId;
        private Long rolId;

        public UsuarioRolId() {
        }

        public UsuarioRolId(Long usuarioId, Long rolId) {
            this.usuarioId = usuarioId;
            this.rolId = rolId;
        }

        public Long getUsuarioId() {
            return usuarioId;
        }

        public void setUsuarioId(Long usuarioId) {
            this.usuarioId = usuarioId;
        }

        public Long getRolId() {
            return rolId;
        }

        public void setRolId(Long rolId) {
            this.rolId = rolId;
        }

        @Override
        public boolean equals(Object o) {
            if (this == o) {
                return true;
            }
            if (!(o instanceof UsuarioRolId that)) {
                return false;
            }
            return Objects.equals(usuarioId, that.usuarioId) && Objects.equals(rolId, that.rolId);
        }

        @Override
        public int hashCode() {
            return Objects.hash(usuarioId, rolId);
        }
    }
}
