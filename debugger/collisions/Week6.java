package debugger.collisions;

import debugger.support.Vec2d;
import debugger.support.interfaces.Week6Reqs;
import debugger.collisions.Week5;

/**
 * Fill this class in during Week 6. Make sure to also change the week variable in Display.java.
 */
public final class Week6 extends Week6Reqs {

	// AXIS-ALIGNED BOXES
	private final Week5 week5= new Week5();
	@Override
	public Vec2d collision(AABShape s1, AABShape s2) {
		return week5.collision(s1,s2);
	}

	@Override
	public Vec2d collision(AABShape s1, CircleShape s2) {
		return week5.collision(s1,s2);
	}

	@Override
	public Vec2d collision(AABShape s1, Vec2d s2) {
		return week5.collision(s1,s2);
	}

	@Override
	public Vec2d collision(AABShape s1, PolygonShape s2) {
		return week5.collision(s1,s2);
	}

	// CIRCLES
	
	@Override
	public Vec2d collision(CircleShape s1, AABShape s2) {
		Vec2d f = collision(s2, s1);
		return f == null ? null : f.reflect();
	}

	@Override
	public Vec2d collision(CircleShape s1, CircleShape s2) {
		return week5.collision(s1,s2);
	}

	@Override
	public Vec2d collision(CircleShape s1, Vec2d s2) {
		return week5.collision(s1,s2);
	}

	@Override
	public Vec2d collision(CircleShape s1, PolygonShape s2) {
		return week5.collision(s1,s2);
	}
	
	// POLYGONS

	@Override
	public Vec2d collision(PolygonShape s1, AABShape s2) {
		Vec2d f = collision(s2, s1);
		return f == null ? null : f.reflect();
	}

	@Override
	public Vec2d collision(PolygonShape s1, CircleShape s2) {
		Vec2d f = collision(s2, s1);
		return f == null ? null : f.reflect();
	}

	@Override
	public Vec2d collision(PolygonShape s1, Vec2d s2) {
		return week5.collision(s1,s2);
	}

	@Override
	public Vec2d collision(PolygonShape s1, PolygonShape s2) {
		return week5.collision(s1,s2);
	}
	
	// RAYCASTING
	
	@Override
	public float raycast(AABShape s1, Ray s2) {
		Vec2d origin = s2.src;
		Vec2d dir = s2.dir;
		Vec2d boxMin = s1.getTopLeft();
		Vec2d boxMax = boxMin.plus(s1.getSize());

		// Handle division by zero for parallel rays
		double tmin = Double.NEGATIVE_INFINITY;
		double tmax = Double.POSITIVE_INFINITY;

		// Check X axis
		if (Math.abs(dir.x) < 1e-10) {
			// Ray is parallel to X axis
			if (origin.x < boxMin.x || origin.x > boxMax.x) {
				return -1; // No intersection
			}
		} else {
			double tx1 = (boxMin.x - origin.x) / dir.x;
			double tx2 = (boxMax.x - origin.x) / dir.x;

			tmin = Math.max(tmin, Math.min(tx1, tx2));
			tmax = Math.min(tmax, Math.max(tx1, tx2));
		}

		// Check Y axis
		if (Math.abs(dir.y) < 1e-10) {
			// Ray is parallel to Y axis
			if (origin.y < boxMin.y || origin.y > boxMax.y) {
				return -1; // No intersection
			}
		} else {
			double ty1 = (boxMin.y - origin.y) / dir.y;
			double ty2 = (boxMax.y - origin.y) / dir.y;

			tmin = Math.max(tmin, Math.min(ty1, ty2));
			tmax = Math.min(tmax, Math.max(ty1, ty2));
		}

		// Check if there's an intersection
		if (tmax < tmin || tmax < 0) {
			return -1; // No intersection
		}

		// Return the closest intersection point (must be non-negative)
		if (tmin >= 0) {
			return (float) tmin;
		} else if (tmax >= 0) {
			return (float) tmax;
		}

		return -1;
	}
	
	@Override
	public float raycast(CircleShape s1, Ray s2) {
		Vec2d origin = s2.src;
		Vec2d dir = s2.dir;
		Vec2d center = s1.getCenter();
		double radius = s1.getRadius();

		// Vector from ray origin to circle center
		Vec2d oc = origin.minus(center);

		// Quadratic equation coefficients: at^2 + bt + c = 0
		double a = dir.dot(dir);
		double b = 2.0 * oc.dot(dir);
		double c = oc.dot(oc) - radius * radius;

		// Calculate discriminant
		double discriminant = b * b - 4 * a * c;

		// No intersection if discriminant is negative
		if (discriminant < 0) {
			return -1;
		}

		// Calculate both solutions
		double sqrtDiscriminant = Math.sqrt(discriminant);
		double t1 = (-b - sqrtDiscriminant) / (2 * a);
		double t2 = (-b + sqrtDiscriminant) / (2 * a);

		// Return the closest non-negative intersection
		if (t1 >= 0) {
			return (float) t1;
		} else if (t2 >= 0) {
			return (float) t2;
		}
		return -1;
	}
	
	@Override
	public float raycast(PolygonShape s1, Ray s2) {
		Vec2d origin = s2.src;
		Vec2d dir = s2.dir;
		int numPoints = s1.getNumPoints();

		double minT = Double.POSITIVE_INFINITY;
		boolean hit = false;

		// Check intersection with each edge of the polygon
		for (int i = 0; i < numPoints; i++) {
			Vec2d p1 = s1.getPoint(i);
			Vec2d p2 = s1.getPoint((i + 1) % numPoints);

			// Edge vector
			Vec2d edge = p2.minus(p1);

			// Ray-line segment intersection
			// Ray: P = origin + t * dir
			// Segment: Q = p1 + s * edge, where 0 <= s <= 1
			// Solve: origin + t * dir = p1 + s * edge

			// Using cross product to solve the system:
			// t * (dir × edge) = (p1 - origin) × edge
			// s * (dir × edge) = (p1 - origin) × dir

			double denominator = dir.cross(edge);

			// If denominator is zero, ray and edge are parallel
			if (Math.abs(denominator) < 1e-10) {
				continue;
			}

			Vec2d originToP1 = p1.minus(origin);
			double t = originToP1.cross(edge) / denominator;
			double s = originToP1.cross(dir) / denominator;

			// Check if intersection is valid (t >= 0, 0 <= s <= 1)
			if (t >= 0 && s >= 0 && s <= 1) {
				if (t < minT) {
					minT = t;
					hit = true;
				}
			}
		}

		return hit ? (float) minT : -1;
	}
}
