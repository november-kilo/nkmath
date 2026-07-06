import io.javalin.Javalin;
import io.javalin.apibuilder.ApiBuilder;
import io.javalin.apibuilder.EndpointGroup;
import io.javalin.plugin.bundled.CorsPluginConfig;
import novemberkilo.web.context.ContextWrapper;
import novemberkilo.web.controller.PositionVelocityController;
import novemberkilo.web.controller.SphericalController;

private static final Map<String, EndpointGroup> ROUTES = Map.of(
        "/position/from/spherical/radius/{radius}/theta/{theta}/phi/{phi}",
        () -> ApiBuilder.get((context) -> context.json(new PositionVelocityController(new ContextWrapper(context)).getPositionFromSpherical())),

        "/position-velocity/from/spherical/radius/{radius}/theta/{theta}/phi/{phi}/dradius/{dradius}/dtheta/{dtheta}/dphi/{dphi}",
        () -> ApiBuilder.get((context) -> context.json(new PositionVelocityController(new ContextWrapper(context)).getPositionVelocityFromSphericalRateOfChange())),

        "/spherical/from/position/px/{px}/py/{py}/pz/{pz}",
        () -> ApiBuilder.get((context) -> context.json(new SphericalController(new ContextWrapper(context)).getSphericalFromPosition())),

        "/spherical/from/position-velocity/px/{px}/py/{py}/pz/{pz}/vx/{vx}/vy/{vy}/vz/{vz}",
        () -> ApiBuilder.get((context) -> context.json(new SphericalController(new ContextWrapper(context)).getSphericalRateOfChangeFromPositionVelocity()))
);

void main() {
    Javalin
            .create(config -> {
                config.routes.apiBuilder(() -> ROUTES.forEach(ApiBuilder::path));
                config.bundledPlugins.enableCors(cors -> cors.addRule(CorsPluginConfig.CorsRule::anyHost));
            })
            .start(7070);
}
