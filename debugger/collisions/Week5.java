package debugger.collisions;

import debugger.collisions.Week3;
import debugger.support.Vec2d;
import debugger.support.interfaces.Week5Reqs;

/**
 * Fill this class in during Week 5. Make sure to also change the week variable in Display.java.
 */
public final class Week5 extends Week5Reqs {

	// Helper class for 1D intervals
	private static class Interval {
		double min;
		double max;

		Interval(double min, double max) {
			this.min = min;
			this.max = max;
		}
	}

	// Helper method: Calculate 1D MTV between two intervals
	private static Double intervalMTV(Interval a, Interval b) {
		double aRight = b.max - a.min;
		double aLeft = a.max - b.min;

		if (aLeft < 0 || aRight < 0) {
			return null; // No overlap
		}

		if (aRight < aLeft) {
			return aRight;
		} else {
			return -aLeft;
		}
	}

	// Helper method: Project a polygon onto an axis
	private static Interval projectPolygon(PolygonShape poly, Vec2d axis) {
		double min = poly.getPoint(0).dot(axis);
		double max = min;

		for (int i = 1; i < poly.getNumPoints(); i++) {
			double projection = poly.getPoint(i).dot(axis);
			if (projection < min) min = projection;
			if (projection > max) max = projection;
		}

		return new Interval(min, max);
	}

	// Helper method: Project a circle onto an axis
	private static Interval projectCircle(CircleShape circle, Vec2d axis) {
		double center = circle.getCenter().dot(axis);
		double radius = circle.getRadius();
		return new Interval(center - radius, center + radius);
	}

	// Helper method: Project an AAB onto an axis
	private static Interval projectAAB(AABShape aab, Vec2d axis) {
		Vec2d topLeft = aab.getTopLeft();
		Vec2d size = aab.getSize();

		// Get all four corners
		Vec2d[] corners = {
				topLeft,
				topLeft.plus((float)size.x, 0),
				topLeft.plus(0, (float)size.y),
				topLeft.plus(size)
		};

		double min = corners[0].dot(axis);
		double max = min;

		for (int i = 1; i < 4; i++) {
			double projection = corners[i].dot(axis);
			if (projection < min) min = projection;
			if (projection > max) max = projection;
		}

		return new Interval(min, max);
	}

	// AXIS-ALIGNED BOXES

	@Override
	public Vec2d collision(AABShape s1, AABShape s2) {
		Vec2d pos1 = s1.getTopLeft();
		Vec2d size1 = s1.getSize();
		Vec2d pos2 = s2.getTopLeft();
		Vec2d size2 = s2.getSize();

		// Check if they're colliding first
		boolean colliding = pos1.x < pos2.x + size2.x &&
				pos1.x + size1.x > pos2.x &&
				pos1.y < pos2.y + size2.y &&
				pos1.y + size1.y > pos2.y;

		if (!colliding) {
			return null;
		}

		// Calculate the four possible MTVs
		double moveRight = pos2.x + size2.x - pos1.x;  // Move s1 right
		double moveLeft = pos1.x + size1.x - pos2.x;   // Move s1 left
		double moveDown = pos2.y + size2.y - pos1.y;   // Move s1 down
		double moveUp = pos1.y + size1.y - pos2.y;     // Move s1 up

		// Find the smallest magnitude
		double minMagnitude = Math.min(Math.min(moveRight, moveLeft),
				Math.min(moveDown, moveUp));

		// Return the MTV with the smallest magnitude
		if (minMagnitude == moveRight) {
			return new Vec2d(moveRight, 0);
		} else if (minMagnitude == moveLeft) {
			return new Vec2d(-moveLeft, 0);
		} else if (minMagnitude == moveDown) {
			return new Vec2d(0, moveDown);
		} else {
			return new Vec2d(0, -moveUp);
		}
	}

	@Override
	public Vec2d collision(AABShape s1, CircleShape s2) {
		Vec2d aabPos = s1.getTopLeft();
		Vec2d aabSize = s1.getSize();
		Vec2d circleCenter = s2.getCenter();
		double radius = s2.getRadius();

		// Find the closest point on the AAB to the circle center
		double closestX = Math.max(aabPos.x, Math.min(circleCenter.x, aabPos.x + aabSize.x));
		double closestY = Math.max(aabPos.y, Math.min(circleCenter.y, aabPos.y + aabSize.y));

		Vec2d closestPoint = new Vec2d(closestX, closestY);
		Vec2d toCircle = circleCenter.minus(closestPoint);
		double distance = toCircle.mag();

		// Check if they're colliding
		if (distance >= radius) {
			return null;
		}

		// If the circle center is inside the AAB
		if (closestPoint.equals(circleCenter)) {
			// Find the closest edge
			double distToLeft = circleCenter.x - aabPos.x;
			double distToRight = (aabPos.x + aabSize.x) - circleCenter.x;
			double distToTop = circleCenter.y - aabPos.y;
			double distToBottom = (aabPos.y + aabSize.y) - circleCenter.y;

			double minDist = Math.min(Math.min(distToLeft, distToRight),
					Math.min(distToTop, distToBottom));

			// Push away the closest edge
			if (minDist == distToLeft) {
				return new Vec2d(distToLeft + radius, 0);
			} else if (minDist == distToRight) {
				return new Vec2d(-(distToRight + radius), 0);
			} else if (minDist == distToTop) {
				return new Vec2d(0, distToTop + radius);
			} else {
				return new Vec2d(0, -(distToBottom + radius));
			}
		} else {
			double magnitude = radius - distance;
			Vec2d direction = toCircle.normalize().smult(-1);
			return direction.smult(magnitude);
		}
	}

	@Override
	public Vec2d collision(AABShape s1, Vec2d s2) {
		Vec2d pos = s1.getTopLeft();
		Vec2d size = s1.getSize();

		// Check if point is inside
		boolean inside = s2.x >= pos.x &&
				s2.x <= pos.x + size.x &&
				s2.y >= pos.y &&
				s2.y <= pos.y + size.y;

		if (!inside) {
			return null;
		}

		// Find distance to each edge
		double distToLeft = s2.x - pos.x;
		double distToRight = (pos.x + size.x) - s2.x;
		double distToTop = s2.y - pos.y;
		double distToBottom = (pos.y + size.y) - s2.y;

		// Find the minimum distance (closest edge)
		double minDist = Math.min(Math.min(distToLeft, distToRight),
				Math.min(distToTop, distToBottom));

		// Push toward the closest edge
		if (minDist == distToLeft) {
			return new Vec2d(-distToLeft, 0);
		} else if (minDist == distToRight) {
			return new Vec2d(distToRight, 0);
		} else if (minDist == distToTop) {
			return new Vec2d(0, -distToTop);
		} else {
			return new Vec2d(0, distToBottom);
		}
	}

	@Override
	public Vec2d collision(AABShape s1, PolygonShape s2) {
		// SAT for AAB vs Polygon
		// Axes to test:
		// 1. Polygon's edge normals
		// 2. X axis and Y axis (AAB's normals)

		int numPoints = s2.getNumPoints();

		double minMagnitude = Double.POSITIVE_INFINITY;
		Vec2d mtv = null;

		// Test polygon edge normals
		for (int i = 0; i < numPoints; i++) {
			Vec2d p1 = s2.getPoint(i);
			Vec2d p2 = s2.getPoint((i + 1) % numPoints);

			// Get edge and its perpendicular (normal)
			Vec2d edge = p2.minus(p1);
			Vec2d axis = edge.perpendicular().normalize();

			// Project both shapes onto this axis
			Interval aabProj = projectAAB(s1, axis);
			Interval polyProj = projectPolygon(s2, axis);

			// Check for separation and get MTV
			Double mtv1d = intervalMTV(aabProj, polyProj);
			if (mtv1d == null) {
				return null; // No collision
			}

			if (Math.abs(mtv1d) < minMagnitude) {
				minMagnitude = Math.abs(mtv1d);
				mtv = axis.smult(mtv1d);
			}
		}

		// Test X axis
		Vec2d xAxis = new Vec2d(1, 0);
		Interval aabProjX = projectAAB(s1, xAxis);
		Interval polyProjX = projectPolygon(s2, xAxis);
		Double mtv1dX = intervalMTV(aabProjX, polyProjX);
		if (mtv1dX == null) {
			return null; // No collision
		}
		if (Math.abs(mtv1dX) < minMagnitude) {
			minMagnitude = Math.abs(mtv1dX);
			mtv = xAxis.smult(mtv1dX);
		}

		// Test Y axis
		Vec2d yAxis = new Vec2d(0, 1);
		Interval aabProjY = projectAAB(s1, yAxis);
		Interval polyProjY = projectPolygon(s2, yAxis);
		Double mtv1dY = intervalMTV(aabProjY, polyProjY);
		if (mtv1dY == null) {
			return null; // No collision
		}
		if (Math.abs(mtv1dY) < minMagnitude) {
			minMagnitude = Math.abs(mtv1dY);
			mtv = yAxis.smult(mtv1dY);
		}

		return mtv;
	}

	// CIRCLES

	@Override
	public Vec2d collision(CircleShape s1, AABShape s2) {
		Vec2d f = collision(s2, s1);
		return f == null ? null : f.reflect();
	}

	@Override
	public Vec2d collision(CircleShape s1, CircleShape s2) {
		Vec2d center1 = s1.getCenter();
		Vec2d center2 = s2.getCenter();
		double radius1 = s1.getRadius();
		double radius2 = s2.getRadius();

		// Calculate distance between centers
		Vec2d between = center2.minus(center1);
		double distance = between.mag();
		double radiusSum = radius1 + radius2;

		// Check if they're colliding
		if (distance >= radiusSum) {
			return null;
		}

		// Handle the case where circles have the same center
		if (distance == 0) {
			// Push in arbitrary direction (right)
			return new Vec2d(radiusSum, 0);
		}

		// MTV magnitude: (radius1 + radius2) - distance
		// MTV direction: from center2 toward center1 (to push s1 away from s2)
		double magnitude = radiusSum - distance;
		Vec2d direction = between.normalize().reflect(); // Reflect to point from s2 to s1
		return direction.smult(magnitude);
	}

	@Override
	public Vec2d collision(CircleShape s1, Vec2d s2) {
		Vec2d center = s1.getCenter();
		double radius = s1.getRadius();

		// Calculate distance from center to point
		Vec2d toPoint = s2.minus(center);
		double distance = toPoint.mag();

		// Check if point is inside circle
		if (distance > radius) {
			return null;
		}

		// Handle the case where point is at the center
		if (distance == 0) {
			// Push in arbitrary direction (right)
			return new Vec2d(radius, 0);
		}

		// MTV magnitude: radius - distance
		// MTV direction: from point toward center (to push circle away from point)
		double magnitude = radius - distance;
		Vec2d direction = toPoint.normalize().reflect();
		return direction.smult(magnitude);
	}

	@Override
	public Vec2d collision(CircleShape s1, PolygonShape s2) {
		// SAT for Circle vs Polygon
		// Axes to test:
		// 1. Polygon's edge normals
		// 2. Vector from circle center to closest vertex

		Vec2d circleCenter = s1.getCenter();
		double circleRadius = s1.getRadius();
		int numPoints = s2.getNumPoints();

		double minMagnitude = Double.POSITIVE_INFINITY;
		Vec2d mtv = null;

		// Test polygon edge normals
		for (int i = 0; i < numPoints; i++) {
			Vec2d p1 = s2.getPoint(i);
			Vec2d p2 = s2.getPoint((i + 1) % numPoints);

			// Get edge and its perpendicular (normal)
			Vec2d edge = p2.minus(p1);
			Vec2d axis = edge.perpendicular().normalize();

			// Project both shapes onto this axis
			Interval polyProj = projectPolygon(s2, axis);
			Interval circleProj = projectCircle(s1, axis);

			// Check for separation and get MTV
			Double mtv1d = intervalMTV(circleProj, polyProj);
			if (mtv1d == null) {
				return null; // No collision
			}

			if (Math.abs(mtv1d) < minMagnitude) {
				minMagnitude = Math.abs(mtv1d);
				mtv = axis.smult(mtv1d);
			}
		}

		// Test axis from circle center to closest polygon vertex
		Vec2d closestVertex = s2.getPoint(0);
		double minDist2 = circleCenter.dist2(closestVertex);

		for (int i = 1; i < numPoints; i++) {
			Vec2d vertex = s2.getPoint(i);
			double dist2 = circleCenter.dist2(vertex);
			if (dist2 < minDist2) {
				minDist2 = dist2;
				closestVertex = vertex;
			}
		}

		Vec2d toClosest = closestVertex.minus(circleCenter);
		if (!toClosest.isZero()) {
			Vec2d axis = toClosest.normalize();

			// Project both shapes onto this axis
			Interval polyProj = projectPolygon(s2, axis);
			Interval circleProj = projectCircle(s1, axis);

			// Check for separation and get MTV
			Double mtv1d = intervalMTV(circleProj, polyProj);
			if (mtv1d == null) {
				return null; // No collision
			}

			if (Math.abs(mtv1d) < minMagnitude) {
				minMagnitude = Math.abs(mtv1d);
				mtv = axis.smult(mtv1d);
			}
		}

		return mtv;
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
		// Point in Polygon Algorithm (for counterclockwise polygons)
		// Iterate over the edges and check cross products
		int numPoints = s1.getNumPoints();

		for (int i = 0; i < numPoints; i++) {
			Vec2d p1 = s1.getPoint(i);
			Vec2d p2 = s1.getPoint((i + 1) % numPoints);

			// Construct vector v along the edge
			Vec2d v = p2.minus(p1);

			// Construct vector p from edge start to the point
			Vec2d p = s2.minus(p1);

			// Take the cross product v × p
			double crossProduct = v.cross(p);

			// If any cross product is positive, point is outside
			if (crossProduct > 0) {
				return null;
			}
		}

		// All cross products are negative, point is inside
		// Find the closest edge to push the point out
		double minDistance = Double.POSITIVE_INFINITY;
		Vec2d mtv = null;

		for (int i = 0; i < numPoints; i++) {
			Vec2d p1 = s1.getPoint(i);
			Vec2d p2 = s1.getPoint((i + 1) % numPoints);

			// Get the edge normal (perpendicular, pointing inward for CCW polygon)
			Vec2d edge = p2.minus(p1);
			Vec2d normal = edge.perpendicular().normalize(); // Perpendicular to edge

			// Distance from point to edge along the normal
			Vec2d toPoint = s2.minus(p1);
			double distance = Math.abs(toPoint.dot(normal));

			if (distance < minDistance) {
				minDistance = distance;
				// MTV should push the point toward the closest edge
				// For CCW polygon, perpendicular() gives us (-dy, dx) which points right of the edge
				// We need to push outward, which is opposite to inward normal
				mtv = normal.smult(-distance);
			}
		}

		return mtv;
	}

	@Override
	public Vec2d collision(PolygonShape s1, PolygonShape s2) {
		// SAT for Polygon vs Polygon
		// Test all edge normals from both polygons

		double minMagnitude = Double.POSITIVE_INFINITY;
		Vec2d mtv = null;

		// Test s1's edge normals
		int numPoints1 = s1.getNumPoints();
		for (int i = 0; i < numPoints1; i++) {
			Vec2d p1 = s1.getPoint(i);
			Vec2d p2 = s1.getPoint((i + 1) % numPoints1);

			// Get edge and its perpendicular (normal)
			Vec2d edge = p2.minus(p1);
			Vec2d axis = edge.perpendicular().normalize();

			// Project both shapes onto this axis
			Interval proj1 = projectPolygon(s1, axis);
			Interval proj2 = projectPolygon(s2, axis);

			// Check for separation and get MTV
			Double mtv1d = intervalMTV(proj1, proj2);
			if (mtv1d == null) {
				return null; // No collision
			}

			if (Math.abs(mtv1d) < minMagnitude) {
				minMagnitude = Math.abs(mtv1d);
				mtv = axis.smult(mtv1d);
			}
		}

		// Test s2's edge normals
		int numPoints2 = s2.getNumPoints();
		for (int i = 0; i < numPoints2; i++) {
			Vec2d p1 = s2.getPoint(i);
			Vec2d p2 = s2.getPoint((i + 1) % numPoints2);

			// Get edge and its perpendicular (normal)
			Vec2d edge = p2.minus(p1);
			Vec2d axis = edge.perpendicular().normalize();

			// Project both shapes onto this axis
			Interval proj1 = projectPolygon(s1, axis);
			Interval proj2 = projectPolygon(s2, axis);

			// Check for separation and get MTV
			Double mtv1d = intervalMTV(proj1, proj2);
			if (mtv1d == null) {
				return null; // No collision
			}

			if (Math.abs(mtv1d) < minMagnitude) {
				minMagnitude = Math.abs(mtv1d);
				mtv = axis.smult(mtv1d);
			}
		}

		return mtv;
	}

}