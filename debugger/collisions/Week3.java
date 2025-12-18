package debugger.collisions;

import debugger.support.Vec2d;
import debugger.support.interfaces.Week3Reqs;

/**
 * Fill this class in during Week 3. Make sure to also change the week variable in Display.java.
 */
public final class Week3 extends Week3Reqs {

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
			// Circle center is outside AAB
			// MTV magnitude: radius - distance
			// MTV direction: from closest point toward circle center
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
}
