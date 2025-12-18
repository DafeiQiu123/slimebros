package debugger.collisions;

import debugger.support.Vec2d;
import debugger.support.interfaces.Week2Reqs;

/**
 * Fill this class in during Week 2.
 */
public final class Week2 extends Week2Reqs {

	// AXIS-ALIGNED BOXES
	
	@Override
	public boolean isColliding(AABShape s1, AABShape s2) {
		Vec2d pos1 = s1.getTopLeft();
		Vec2d size1 = s1.getSize();
		Vec2d pos2 = s2.getTopLeft();
		Vec2d size2 = s2.getSize();

		return pos1.x < pos2.x + size2.x &&
				pos1.x + size1.x > pos2.x &&
				pos1.y < pos2.y + size2.y &&
				pos1.y + size1.y > pos2.y;

	}

	@Override
	public boolean isColliding(AABShape s1, CircleShape s2) {
		Vec2d aabPos = s1.getTopLeft();
		Vec2d aabSize = s1.getSize();
		Vec2d circleCenter = s2.getCenter();

		double closestX = Math.max(aabPos.x, Math.min(circleCenter.x, aabPos.x + aabSize.x));
		double closestY = Math.max(aabPos.y, Math.min(circleCenter.y, aabPos.y + aabSize.y));

		double dx = circleCenter.x - closestX;
		double dy = circleCenter.y - closestY;
		double distanceSquared = dx * dx + dy * dy;

		float radius = s2.getRadius();
		return distanceSquared < radius * radius;
	}

	@Override
	public boolean isColliding(AABShape s1, Vec2d s2) {
		Vec2d pos = s1.getTopLeft();
		Vec2d size = s1.getSize();

		return s2.x >= pos.x &&
				s2.x <= pos.x + size.x &&
				s2.y >= pos.y &&
				s2.y <= pos.y + size.y;
	}

	// CIRCLES
	
	@Override
	public boolean isColliding(CircleShape s1, AABShape s2) {
		return isColliding(s2, s1);
	}

	@Override
	public boolean isColliding(CircleShape s1, CircleShape s2) {
		Vec2d center1 = s1.getCenter();
		Vec2d center2 = s2.getCenter();

		double dx = center1.x - center2.x;
		double dy = center1.y - center2.y;
		double distanceSquared = dx * dx + dy * dy;

		float radiusSum = s1.getRadius() + s2.getRadius();
		return distanceSquared < radiusSum * radiusSum;
	}

	@Override
	public boolean isColliding(CircleShape s1, Vec2d s2) {
		Vec2d center = s1.getCenter();

		double dx = s2.x - center.x;
		double dy = s2.y - center.y;
		double distanceSquared = dx * dx + dy * dy;

		float radius = s1.getRadius();
		return distanceSquared <= radius * radius;
	}

	
}
