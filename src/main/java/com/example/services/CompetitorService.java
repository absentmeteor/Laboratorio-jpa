package com.example.services;

import com.example.PersistenceManager;
import com.example.models.Competitor;
import javax.annotation.PostConstruct;
import javax.persistence.EntityManager;
import javax.persistence.PersistenceContext;
import javax.persistence.Query;
import javax.ws.rs.*;
import javax.ws.rs.core.MediaType;
import javax.ws.rs.core.Response;
import java.util.List;
import org.codehaus.jettison.json.JSONObject;

@Path("/competitors")
public class CompetitorService {

    private EntityManager getEntityManager() {
        return PersistenceManager.getInstance()
                .getEntityManagerFactory()
                .createEntityManager();
    }

    @GET
    @Path("/get")
    @Produces(MediaType.APPLICATION_JSON)
    public Response getAll() {
        EntityManager em = getEntityManager();
        Query q = em.createQuery("select u from Competitor u order by u.surname ASC");
        List<Competitor> competitors = q.getResultList();
        em.close();
        return Response.status(200)
                .header("Access-Control-Allow-Origin", "*")
                .entity(competitors).build();
    }

    @POST
    @Path("/add")
    @Consumes(MediaType.APPLICATION_JSON)
    @Produces(MediaType.APPLICATION_JSON)
    public Response createCompetitor(Competitor competitor) {
        EntityManager em = getEntityManager();
        JSONObject rta = new JSONObject();
        try {
            em.getTransaction().begin();
            em.persist(competitor);
            em.getTransaction().commit();
            em.refresh(competitor);
            rta.put("competitor_id", competitor.getId());
        } catch (Throwable t) {
            t.printStackTrace();
            if (em.getTransaction().isActive()) {
                em.getTransaction().rollback();
            }
        } finally {
            em.close();
        }
        return Response.status(200)
                .header("Access-Control-Allow-Origin", "*")
                .entity(rta.toString()).build();
    }

    @POST
    @Path("/login")
    @Consumes(MediaType.APPLICATION_JSON)
    @Produces(MediaType.APPLICATION_JSON)
    public Response login(Competitor loginData) {
        EntityManager em = getEntityManager();
        try {
            Query q = em.createQuery(
                "select c from Competitor c where c.email = :email and c.password = :password");
            q.setParameter("email", loginData.getEmail());
            q.setParameter("password", loginData.getPassword());
            List<Competitor> result = q.getResultList();
            if (result.isEmpty()) {
                return Response.status(Response.Status.UNAUTHORIZED)
                        .header("Access-Control-Allow-Origin", "*")
                        .entity("Credenciales invalidas").build();
            }
            return Response.status(200)
                    .header("Access-Control-Allow-Origin", "*")
                    .entity(result.get(0)).build();
        } finally {
            em.close();
        }
    }
}