/*
 * The SmartQuark Project Java Edition
 * Copyright (c) Alessio Saltarin, 2026
 * This software is licensed under ISC License
 * See LICENSE
 */

package net.littlelite.controller.web;

import io.quarkus.qute.Template;
import io.quarkus.qute.TemplateInstance;
import jakarta.inject.Inject;
import jakarta.ws.rs.GET;
import jakarta.ws.rs.Path;
import jakarta.ws.rs.Produces;
import jakarta.ws.rs.core.MediaType;

@Path("/scalar")
public class ScalarController
{
    private final Template scalar;

    @Inject
    public ScalarController(Template scalar)
    {
        this.scalar = scalar;
    }

    @GET
    @Produces(MediaType.TEXT_HTML)
    public TemplateInstance get()
    {
        return this.scalar.instance();
    }
}
