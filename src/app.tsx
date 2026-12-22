import { Router } from "@solidjs/router";
import { FileRoutes } from "@solidjs/start/router";
import { Suspense } from "solid-js";

export default function App() {
  const base = import.meta.env.BASE_URL || "/";
  const routerBase = base === "/" ? "/" : base.replace(/\/+$/, "");

  return (
    <Router
      base={routerBase}
      root={props => (
        <>
          <Suspense>{props.children}</Suspense>
        </>
      )}
    >
      <FileRoutes />
    </Router>
  );
}
